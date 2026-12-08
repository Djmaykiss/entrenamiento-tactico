[Setup]
AppId={{DE96C0A2-2B8B-4C75-9B31-25D585644F90}
AppName=Entrenamiento Táctico
AppVersion=1.1
AppPublisher=Michael Pérez · Markingwebs
AppPublisherURL=https://markingwebs.com/
DefaultDirName={localappdata}\Programs\Entrenamiento Tactico
DefaultGroupName=Entrenamiento Táctico
PrivilegesRequired=lowest
OutputDir=..\dist
OutputBaseFilename=Entrenamiento-Tactico-Setup
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
UninstallDisplayIcon={app}\Entrenamiento-Tactico.exe
[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"
[Tasks]
Name: "desktopicon"; Description: "Crear acceso directo en el escritorio"; Flags: unchecked
[Files]
Source: "..\dist\Entrenamiento-Tactico.exe"; DestDir: "{app}"; Flags: ignoreversion
[Icons]
Name: "{group}\Entrenamiento Táctico"; Filename: "{app}\Entrenamiento-Tactico.exe"
Name: "{autodesktop}\Entrenamiento Táctico"; Filename: "{app}\Entrenamiento-Tactico.exe"; Tasks: desktopicon
[Run]
Filename: "{app}\Entrenamiento-Tactico.exe"; Description: "Abrir Entrenamiento Táctico"; Flags: nowait postinstall skipifsilent
