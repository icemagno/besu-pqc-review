@echo off
REM Gera a imagem Docker do estado atual do repositorio (B0, B1.x ou B2.x).
REM Uso: run\build-docker.bat [tag]   (padrao: besu-pqc:local)
cd /d "%~dp0.."
set TAG=%1
if "%TAG%"=="" set TAG=besu-pqc:local
docker build -f run\Dockerfile -t %TAG% .
