#!/bin/sh

set -eu

CHAVE_PRIVADA="/keys/privateKey.pem"
CHAVE_PUBLICA="/keys/publicKey.pem"

echo "FinTrack - Geracao de chaves RSA"

# Preserva as chaves existentes
if [ -f "$CHAVE_PRIVADA" ] && [ -f "$CHAVE_PUBLICA" ]; then
    echo "As chaves RSA ja existem."
    echo "Nenhuma chave foi alterada."
    exit 0
fi

# Evita substituir um par incompleto
if [ -e "$CHAVE_PRIVADA" ] || [ -e "$CHAVE_PUBLICA" ]; then
    echo "ERRO: Foi encontrado um par incompleto de chaves."
    echo "Verifique o diretorio de chaves antes de continuar."
    exit 1
fi

# Instala o OpenSSL no container temporario
apk add --no-cache openssl

# Restringe as permissoes iniciais dos arquivos
umask 077

# Gera a chave privada RSA
openssl genpkey \
    -algorithm RSA \
    -out "$CHAVE_PRIVADA" \
    -pkeyopt rsa_keygen_bits:2048

# Extrai a chave publica
openssl pkey \
    -in "$CHAVE_PRIVADA" \
    -pubout \
    -out "$CHAVE_PUBLICA"

# Configura as permissoes
chmod 600 "$CHAVE_PRIVADA"
chmod 644 "$CHAVE_PUBLICA"

# Ajusta o proprietario dos arquivos no Linux
if [ -n "${HOST_UID:-}" ] && [ -n "${HOST_GID:-}" ]; then
    chown "$HOST_UID:$HOST_GID" \
        "$CHAVE_PRIVADA" "$CHAVE_PUBLICA"
fi

echo "Chaves RSA geradas com sucesso."
echo "Chave privada: privateKey.pem"
echo "Chave publica: publicKey.pem"