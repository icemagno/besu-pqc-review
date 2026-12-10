@echo off
REM Executa o no Besu em conteiner. Uso: run\run-docker.bat [tag] [args do besu]
set TAG=%1
if "%TAG%"=="" set TAG=besu-pqc:local
docker run --name besu-pqc-node --rm -p 8545:8545 -p 8546:8546 -p 9545:9545 -p 30303:30303 -p 30303:30303/udp %TAG% %2 %3 %4 %5 %6 %7 %8 %9
