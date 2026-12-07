
#!/usr/bin/env bash

set -Eeuo pipefail
shopt -s inherit_errexit

# Executar sempre a partir da raiz do projeto
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd -- "$SCRIPT_DIR/.." && pwd)"

cd "$PROJECT_DIR"

# ==========================================
# FinTrack - Carga de dados de demonstracao
# ==========================================

BASE_TRANSACOES="${BASE_TRANSACOES:-http://localhost:8081}"
BASE_METAS="${BASE_METAS:-http://localhost:8082}"

USUARIO_ID="${1:-usuario-01}"

echo "=========================================="
echo " FinTrack - Dados de Demonstracao"
echo " Usuario: $USUARIO_ID"
echo "=========================================="

# Dependencias
for comando in curl jq docker date; do
    if ! command -v "$comando" >/dev/null 2>&1; then
        echo "ERRO: comando ausente: $comando" >&2

        if [[ "$comando" == "jq" ]]; then
            echo "Linux: sudo apt install jq" >&2
            echo "Windows: winget install --id jqlang.jq -e" >&2
        fi

        if [[ "$comando" == "docker" ]]; then
            echo "Instale o Docker e o Docker Compose." >&2
        fi

        exit 1
    fi
done

# Verificar Docker Compose
if ! docker compose version >/dev/null 2>&1; then
    echo "ERRO: Docker Compose indisponivel." >&2
    exit 1
fi

# Verificar Docker Engine
if ! docker info >/dev/null 2>&1; then
    echo "ERRO: Docker Engine indisponivel." >&2
    echo "Verifique se o Docker esta em execucao." >&2
    exit 1
fi

# Verificar servicos
echo
echo "[1/6] Verificando microservicos..."

curl -fsS "$BASE_TRANSACOES/q/health" |
    jq -e '.status == "UP"' >/dev/null

curl -fsS "$BASE_METAS/q/health" |
    jq -e '.status == "UP"' >/dev/null

echo "Microservicos disponiveis."

# Gerar JWT
echo
echo "[2/6] Gerando token JWT..."

TOKEN=$(docker compose --profile tools run \
    --rm --no-deps -T token "$USUARIO_ID")

if ! [[ "$TOKEN" =~ ^[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+$ ]]; then
    echo "ERRO: token JWT invalido."
    exit 1
fi

AUTH="Authorization: Bearer $TOKEN"

# Funcoes REST
get_api() {
    curl -fsS "$1" -H "$AUTH"
}

post_api() {
    curl -fsS -X POST "$1" \
        -H "$AUTH" \
        -H "Content-Type: application/json" \
        -d "$2"
}

# Consultas
echo
echo "[3/6] Consultando registros existentes..."

categorias=$(get_api "$BASE_TRANSACOES/api/categorias")
transacoes=$(get_api "$BASE_TRANSACOES/api/transacoes")
metas=$(get_api "$BASE_METAS/api/metas")
orcamentos=$(get_api "$BASE_METAS/api/orcamentos")

# Criar categorias se necessario
echo
echo "[4/6] Verificando categorias..."

obter_categoria() {
    local nome="$1"
    local tipo="$2"

    echo "$categorias" | jq -r \
        --arg nome "$nome" \
        --arg tipo "$tipo" \
        '.[] | select(.nome == $nome and .tipo == $tipo) | .id' |
        head -n 1
}

garantir_categoria() {
    local nome="$1"
    local tipo="$2"
    local id

    id=$(obter_categoria "$nome" "$tipo")

    if [[ -n "$id" ]]; then
        echo "Categoria existente: $nome (ID $id)" >&2
    else
        post_api "$BASE_TRANSACOES/api/categorias" \
            "$(jq -n --arg nome "$nome" --arg tipo "$tipo" \
                '{nome:$nome,tipo:$tipo}')" >/dev/null

        categorias=$(get_api "$BASE_TRANSACOES/api/categorias")
        id=$(obter_categoria "$nome" "$tipo")

        if [[ -z "$id" ]]; then
            echo "ERRO: categoria nao encontrada apos cadastro: $nome"
            exit 1
        fi

        echo "Categoria criada: $nome (ID $id)" >&2
    fi

    printf '%s' "$id"
}

# Capturar IDs sem misturar mensagens com a saida
categoria_alimentacao=$(garantir_categoria "Alimentação" "DESPESA")
categoria_salario=$(garantir_categoria "Salário" "RECEITA")
categoria_transporte=$(garantir_categoria "Transporte" "DESPESA")
categoria_lazer=$(garantir_categoria "Lazer" "DESPESA")

# Criar transacoes sem duplicar
echo
echo "[5/6] Verificando transacoes..."

garantir_transacao() {
    local descricao="$1"
    local valor="$2"
    local tipo="$3"
    local categoria_id="$4"

    local existe

    existe=$(echo "$transacoes" | jq -r \
        --arg descricao "$descricao" \
        --arg valor "$valor" \
        --arg tipo "$tipo" \
        --argjson categoria_id "$categoria_id" \
        '[.[] |
            select(
                .descricao == $descricao and
                (.valor | tonumber) == ($valor | tonumber) and
                .tipo == $tipo and
                .categoria.id == $categoria_id
            )] | length')

    if [[ "$existe" -gt 0 ]]; then
        echo "Transacao existente: $descricao"
    else
        post_api "$BASE_TRANSACOES/api/transacoes" \
            "$(jq -n \
                --arg descricao "$descricao" \
                --arg valor "$valor" \
                --arg tipo "$tipo" \
                --argjson categoria_id "$categoria_id" \
                '{
                    descricao:$descricao,
                    valor:($valor|tonumber),
                    tipo:$tipo,
                    categoriaId:$categoria_id
                }')" >/dev/null

        transacoes=$(get_api "$BASE_TRANSACOES/api/transacoes")
        echo "Transacao criada: $descricao"
    fi
}

# Criar orcamentos
echo
echo "Verificando orcamentos..."

garantir_orcamento() {
    local categoria_id="$1"
    local limite="$2"
    local existe

    existe=$(echo "$orcamentos" | jq -r \
        --argjson categoria_id "$categoria_id" \
        '[.[] | select(.categoriaId == $categoria_id)] | length')

    if [[ "$existe" -gt 0 ]]; then
        echo "Orcamento existente: categoria $categoria_id"
    else
        post_api "$BASE_METAS/api/orcamentos" \
            "$(jq -n \
                --argjson categoria_id "$categoria_id" \
                --arg limite "$limite" \
                '{
                    categoriaId:$categoria_id,
                    limiteMensal:($limite|tonumber)
                }')" >/dev/null

        orcamentos=$(get_api "$BASE_METAS/api/orcamentos")
        echo "Orcamento criado: categoria $categoria_id"
    fi
}

garantir_orcamento "$categoria_alimentacao" "600.00"
garantir_orcamento "$categoria_transporte" "300.00"
garantir_orcamento "$categoria_lazer" "200.00"

garantir_transacao "Salario mensal" "3000.00" "RECEITA" "$categoria_salario"

garantir_transacao "Compras no supermercado" "450.00" "DESPESA" "$categoria_alimentacao"
garantir_transacao "Compras na padaria" "100.00" "DESPESA" "$categoria_alimentacao"
garantir_transacao "Cafe da manha" "20.00" "DESPESA" "$categoria_alimentacao"
garantir_transacao "Almoco no restaurante" "50.00" "DESPESA" "$categoria_alimentacao"
garantir_transacao "Teste de alerta corrigido" "10.00" "DESPESA" "$categoria_alimentacao"

garantir_transacao "Combustivel" "200.00" "DESPESA" "$categoria_transporte"
garantir_transacao "Teste JWT - Transporte 80%" "50.00" "DESPESA" "$categoria_transporte"
garantir_transacao "Teste JWT - Transporte ultrapassado" "60.00" "DESPESA" "$categoria_transporte"

garantir_transacao "Cinema" "100.00" "DESPESA" "$categoria_lazer"
garantir_transacao "Passeio" "70.00" "DESPESA" "$categoria_lazer"
garantir_transacao "Ingresso para evento" "40.00" "DESPESA" "$categoria_lazer"

# Criar metas
echo
echo "Verificando metas..."

prazo_notebook=$(date -d "+180 days" +%F)
prazo_reserva=$(date -d "+365 days" +%F)

garantir_meta() {
    local nome="$1"
    local objetivo="$2"
    local prazo="$3"
    local existe

    existe=$(echo "$metas" | jq -r \
        --arg nome "$nome" \
        '[.[] | select(.nome == $nome)] | length')

    if [[ "$existe" -gt 0 ]]; then
        echo "Meta existente: $nome"
    else
        post_api "$BASE_METAS/api/metas" \
            "$(jq -n \
                --arg nome "$nome" \
                --arg objetivo "$objetivo" \
                --arg prazo "$prazo" \
                '{
                    nome:$nome,
                    valorObjetivo:($objetivo|tonumber),
                    prazo:$prazo
                }')" >/dev/null

        metas=$(get_api "$BASE_METAS/api/metas")
        echo "Meta criada: $nome"
    fi
}

garantir_meta "Comprar um notebook" "5000.00" "$prazo_notebook"
garantir_meta "Reserva de emergência" "10000.00" "$prazo_reserva"


# Criar aportes de demonstracao
echo
echo "Verificando aportes..."

garantir_aportes() {
    local nome="$1"
    local objetivo="$2"
    local primeiro="$3"
    local segundo="$4"

    local meta
    local id
    local atual
    local historico

    meta=$(get_api "$BASE_METAS/api/metas" |
        jq -ce --arg nome "$nome" \
        '[.[] | select(.nome == $nome)] |
        if length == 1 then .[0]
        else error("Meta ausente ou duplicada")
        end')

    id=$(echo "$meta" | jq -r '.id')
    atual=$(echo "$meta" | jq -r '.valorAtual')

    if ! echo "$meta" | jq -e \
        --argjson objetivo "$objetivo" \
        '.valorObjetivo == $objetivo' >/dev/null; then

        echo "Meta com objetivo diferente: $nome. Preservada."
        return 0
    fi

    historico=$(get_api "$BASE_METAS/api/metas/$id/aportes")

    if echo "$historico" | jq -e 'length == 0' >/dev/null &&
        jq -ne --argjson atual "$atual" '$atual == 0' >/dev/null; then

        post_api "$BASE_METAS/api/metas/$id/aportes" \
            "$(jq -n --argjson valor "$primeiro" \
                '{valor:$valor}')" >/dev/null

        echo "Primeiro aporte criado: $nome"

    elif ! echo "$historico" | jq -e \
        --argjson primeiro "$primeiro" \
        --argjson atual "$atual" \
        'length == 1 and
         .[0].valor == $primeiro and
         $atual == $primeiro' >/dev/null; then

        echo "Aportes existentes preservados: $nome"
        return 0
    fi

    post_api "$BASE_METAS/api/metas/$id/aportes" \
        "$(jq -n --argjson valor "$segundo" \
            '{valor:$valor}')" >/dev/null

    echo "Segundo aporte criado: $nome"
}

garantir_aportes "Comprar um notebook" 5000 500 1000
garantir_aportes "Reserva de emergência" 10000 1000 1500


# Resultado
echo
echo "[6/6] Validando resultados..."

total_categorias=$(get_api "$BASE_TRANSACOES/api/categorias" | jq length)
total_transacoes=$(get_api "$BASE_TRANSACOES/api/transacoes" | jq length)
total_metas=$(get_api "$BASE_METAS/api/metas" | jq length)
total_orcamentos=$(get_api "$BASE_METAS/api/orcamentos" | jq length)

echo "Categorias: $total_categorias"
echo "Transacoes: $total_transacoes"
echo "Metas: $total_metas"
echo "Orcamentos: $total_orcamentos"

echo
echo "=========================================="
echo " Carga de demonstracao concluida!"
echo " Usuario: $USUARIO_ID"
echo "=========================================="
