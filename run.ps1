<#
PowerShell helper to compile and run the ResearchLibrarySystem project.

Usage examples (from project root or by running the script file):

# Compile and run the default main (StudentLogin) in foreground (shows console output):
.\run.ps1 -Foreground

# Compile and run AdminLogin in background (detached):
.\run.ps1 -MainClass InformationManagement.AdminLogin

# Force a rebuild and run in foreground:
.\run.ps1 -Rebuild -Foreground

Parameters:
-MainClass : Fully-qualified main class to run. Default: InformationManagement.StudentLogin
-Foreground: If present, runs `java` in the current console so you see stdout/stderr. Otherwise it starts detached.
-Rebuild   : If present, deletes and recreates `bin` before compiling.
#>

param(
    [string]$MainClass = 'InformationManagement.StudentLogin',
    [switch]$Foreground,
    [switch]$Rebuild
)

# Determine project root (location of this script)
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
Set-Location $ScriptDir

$srcDir = Join-Path $ScriptDir 'src'
$binDir = Join-Path $ScriptDir 'bin'
$jarDir = Join-Path $ScriptDir 'jar'

if ($Rebuild -and (Test-Path $binDir)) {
    Write-Host "Rebuild requested: removing existing bin directory..."
    Remove-Item -Recurse -Force $binDir
}

if (-not (Test-Path $binDir)) {
    New-Item -ItemType Directory -Path $binDir | Out-Null
}

# Collect jars for classpath
$jars = Get-ChildItem -Path $jarDir -Filter *.jar -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName }
$classpath = @()
$classpath += $binDir
if ($jars) { $classpath += $jars }
$cp = ($classpath -join ';')

# Gather .java sources
$sources = Get-ChildItem -Path $srcDir -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $sources) {
    Write-Error "No Java sources found under $srcDir"
    exit 1
}

Write-Host "Compiling $($sources.Count) Java files into $binDir..."

# Invoke javac
& javac -cp $cp -d $binDir $sources
$javacExit = $LASTEXITCODE
if ($javacExit -ne 0) {
    Write-Error "javac failed with exit code $javacExit"
    exit $javacExit
}
Write-Host "Compilation successful."

# Run the selected main class
if ($Foreground) {
    Write-Host "Running $MainClass in foreground (console attached)..."
    & java -cp $cp $MainClass
    exit $LASTEXITCODE
} else {
    Write-Host "Starting $MainClass detached (background)..."
    Start-Process -FilePath java -ArgumentList "-cp", "$cp", "$MainClass"
    Write-Host "Process started."
}
