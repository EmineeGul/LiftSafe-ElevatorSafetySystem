@echo off
setlocal
cd /d "%~dp0panel" || exit /b 1
set "VENV=%LOCALAPPDATA%\LiftSafePanel\venv"
if not exist "%VENV%\Scripts\python.exe" (
    python -m venv "%VENV%" || exit /b 1
)
"%VENV%\Scripts\python.exe" -I -c "import streamlit,sys; sys.exit(streamlit.__version__!='1.69.0')" >nul 2>&1
if errorlevel 1 (
    "%VENV%\Scripts\python.exe" -I -m pip install --disable-pip-version-check streamlit==1.69.0 || exit /b 1
)
"%VENV%\Scripts\python.exe" -I -B -X utf8 -m streamlit run app.py --server.address=127.0.0.1 --server.port=8501 --server.enableXsrfProtection=true --server.enableCORS=true
