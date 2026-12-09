[Setup]
AppId={{E4CE83B8-7764-4FA8-BCB8-F5F970C915A1}
AppName=Entrenamiento Táctico Beta
AppVersion=2.1
AppPublisher=Michael Pérez · Markingwebs
AppPublisherURL=https://markingwebs.com/
DefaultDirName={localappdata}\Programs\Entrenamiento Tactico Beta
DefaultGroupName=Entrenamiento Táctico Beta
PrivilegesRequired=lowest
OutputDir=..\dist
OutputBaseFilename=Entrenamiento-Tactico-Beta-Setup
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
UninstallDisplayIcon={app}\Entrenamiento-Tactico-Pruebas.exe
[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"
[Tasks]
Name: "desktopicon"; Description: "Crear acceso directo en el escritorio"; Flags: unchecked
[Files]
Source: "..\dist\Entrenamiento-Tactico-Pruebas.exe"; DestDir: "{app}"; Flags: ignoreversion
[Icons]
Name: "{group}\Entrenamiento Táctico Beta"; Filename: "{app}\Entrenamiento-Tactico-Pruebas.exe"
Name: "{autodesktop}\Entrenamiento Táctico Beta"; Filename: "{app}\Entrenamiento-Tactico-Pruebas.exe"; Tasks: desktopicon
[Run]
Filename: "{app}\Entrenamiento-Tactico-Pruebas.exe"; Description: "Abrir Entrenamiento Táctico"; Flags: nowait postinstall skipifsilent
