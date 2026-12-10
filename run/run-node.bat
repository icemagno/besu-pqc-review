@echo off
REM Script de Inicializacao do No Hyperledger Besu (estado conforme tag Git)
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%

cd /d "%~dp0.."
echo ===================================================
echo Iniciando Hyperledger Besu (estado conforme tag Git) ...
echo ===================================================

call build\install\besu\bin\besu.bat ^
  --config-file=run\config.toml ^
  --genesis-file=run\genesis.json ^
  --data-path=data\node1 ^
  --node-private-key-file=run\key ^
  --permissions-nodes-config-file=run\permissions_config.toml ^
  --permissions-accounts-config-file=run\permissions_config.toml %*
