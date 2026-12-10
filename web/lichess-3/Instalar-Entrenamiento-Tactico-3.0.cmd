@echo off
setlocal
set "TACTICO_INSTALLER=%~f0"
title Instalador - Entrenamiento Tactico 3.0
powershell.exe -NoLogo -NoProfile -Command "$lines=[IO.File]::ReadAllLines($env:TACTICO_INSTALLER); $i=[Array]::IndexOf($lines, ':PS_BEGIN'); & ([scriptblock]::Create(($lines[($i+1)..($lines.Length-1)] -join [Environment]::NewLine)))"
if errorlevel 1 echo Instalacion no completada.
pause
exit /b
:PS_BEGIN
$ErrorActionPreference = 'Stop'
try {
  $dir = Join-Path $env:LOCALAPPDATA 'Markingwebs\EntrenamientoTactico\Aplicacion3'
  New-Item -ItemType Directory -Force -Path $dir | Out-Null
  $python = $null
  foreach ($candidate in @('python.exe','py.exe')) {
    if (Get-Command $candidate -ErrorAction SilentlyContinue) {
      $result = & $candidate -c 'import sys; print(sys.executable)' 2>$null
      if ($LASTEXITCODE -eq 0 -and $result) { $python = [string]($result | Select-Object -Last 1); break }
    }
  }
  if (-not $python -or -not (Test-Path -LiteralPath $python)) { throw 'Instala Python 3 desde python.org y vuelve a ejecutar este instalador.' }
  $pythonw = Join-Path (Split-Path -Parent $python) 'pythonw.exe'
  if (-not (Test-Path -LiteralPath $pythonw)) { throw 'No se encontro pythonw.exe.' }
  & $python -m pip install --disable-pip-version-check pywebview python-chess
  if ($LASTEXITCODE -ne 0) { throw 'No se pudieron instalar las dependencias.' }
  $app = Join-Path $dir 'Entrenamiento-Tactico-3.0-Lichess-Contadores.pyw'
  $ico = Join-Path $dir 'icono.ico'
  $temp = $app + '.download'
  [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
  Invoke-WebRequest -UseBasicParsing -Uri 'https://entrenamiento-tactico.netlify.app/lichess-3/Entrenamiento-Tactico-3.0-Lichess-Contadores.pyw' -OutFile $temp
  $bytes = [IO.File]::ReadAllBytes($temp)
  $prefix = [Text.Encoding]::ASCII.GetBytes("blob $($bytes.Length)" + [char]0)
  $hash = [BitConverter]::ToString([Security.Cryptography.SHA1]::Create().ComputeHash([byte[]]($prefix + $bytes))).Replace('-','').ToLowerInvariant()
  if ($hash -ne '8e88b6eaf10b63f966f83d09ad2d24e8e3e8c629') { Remove-Item -LiteralPath $temp; throw 'La descarga no coincide con la version del instalador.' }
  Move-Item -Force -LiteralPath $temp -Destination $app
  [IO.File]::WriteAllBytes($ico,[Convert]::FromBase64String('AAABAAEAMDAAAAAAIACjAwAAFgAAAIlQTkcNChoKAAAADUlIRFIAAAAwAAAAMAgDAAAAYNwJtQAAAEhQTFRFmP4/juU/OOQtIGgrCS5HCiFHBCAnBxg3BhY0AxckBhMtBRAqAxIgBBAjAw0iAwseAgseAgscAwkdAgoeAgkdAgkbAQkcAwgZkdn9BAAAAxZJREFUeJx1loeC4yAMRHHBjRgMhvD/f3ojCTDe3ZsUp8xDQgISdV8kdzlHjys4f3u8CCFcLnh/0aPpjkHd5bXD3SdWuTQF9xC3qn6XcjjNYR4dB+6QOVNODVGUC5JJ+dDz/3XkmpgiN/wGn2qtV5Yu6hGbHuC68gY7WbdtfTGvIJy6In/aZl38W0X+IFIF/Dk/dgYWiFN8Ec4z4FzWs9hREviXonnuGVx0ljlgwppH5yKyd4Lmh6jpWS+A1mu1i3+ZlFIDmDcxr8lRSp6B4wUMihFE6UNoAWz1o7G7+EeyD4QsS6sYLlhiKvgTANmN2fdufLiHSqzSU+18QAQA4i9A8RdiXtYmAEgJEbbqF4CdpHEZVAnBZeeULgZgP8+TAfi5SpgECoU3REhLtbs8AFsBjgBvSWkYx3EZKYTYj2N1tLx7QDogJSL/iPcAltImAW6rxf/57HvxU/6saRpGAqRJAG51xwqA+HCLx4mcAixjA4xZHbboHV4AlR5XP409sEjd1ztGFZMAnBOIkfzoRQOmAhx/A9BOrRuGMgcGjhIhxKRi+AHsslYFwLKCf2f/SRGSCoiwdcCyDE+VJuwM+Hce/zSbq0CtKwpbOlGnADfE5xSANocHKAHEP4pdgLMDWoTa6uIfJ3J/YKXv7bmFlDqAE/oNfACcNJ7tI1ARPrJYXyoRTkzAEpDqpAmQxTpQ8XuEI0DW2u2mLYo+8I7bu8Uqa1vmzYAlv2GAGkd72rQAL00APjw8AQ4/KDE5OQTY/4eIsAUIBMQgx8y+7KXJw9DHmTogAQgxrxJi2afhZ0YCiN8eJnOEZOSo/FXTllIBVpt40jHplhTXneT9p4nMFwJsOQQ0TkII8QL848fmt9igCEApRZ5FI8Quuko6DgFWk1EkmnRPHLK1cSR6x2I/xrfbkclZACIE4dOAxnz89GQwforfFiGmbOSALud4XT1Sf/yQOfhZSi5frEPDvwP1pN46GZeRz7ekdAsSU8o50dNfKh5JiW4s/Feh/yLf9P22/yX4BN+GDqDUQmqf1C+KJwR+BH5Pz+kfUlZafKBZLGsAAAAASUVORK5CYII='))
  $shell = New-Object -ComObject WScript.Shell
  foreach ($folder in @([Environment]::GetFolderPath('DesktopDirectory'),[Environment]::GetFolderPath('Programs'))) {
    $link = $shell.CreateShortcut((Join-Path $folder 'Entrenamiento Tactico 3.0.lnk'))
    $link.TargetPath = $pythonw
    $link.Arguments = '"' + $app + '"'
    $link.WorkingDirectory = $dir
    $link.IconLocation = $ico + ',0'
    $link.Save()
  }
  Write-Host 'Instalacion completada.' -ForegroundColor Green
  Start-Process -FilePath $pythonw -ArgumentList ('"' + $app + '"') -WorkingDirectory $dir
  exit 0
} catch { Write-Host $_ -ForegroundColor Red; exit 1 }
