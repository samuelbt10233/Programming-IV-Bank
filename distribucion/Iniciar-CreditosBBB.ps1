$ErrorActionPreference = 'Stop'

try {
    # Tomcat solo necesita un JRE/JDK con bin\java.exe
    $javaHome = $env:JAVA_HOME
    if (-not $javaHome -or -not (Test-Path -LiteralPath (Join-Path $javaHome 'bin\java.exe') -PathType Leaf)) {
        $javaHome = Read-Host 'Escribe la ruta a la carpeta de Java (JDK o JRE), sin incluir \bin'
        $javaHome = $javaHome.Trim().Trim('"')
    }
    if (-not $javaHome -or -not (Test-Path -LiteralPath (Join-Path $javaHome 'bin\java.exe') -PathType Leaf)) {
        throw 'No se encontro Java. Instala Java 8 o superior y configura JAVA_HOME segun la guia.'
    }

    $listeners = [System.Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners()
    if ($listeners.Port -contains 8080) {
        throw 'El puerto 8080 esta ocupado. Si Creditos BBB ya esta abierto, usa http://localhost:8080/creditosBBB-web/inicio. Si lo usa otro servidor local, detenlo antes de continuar.'
    }
    if (-not ($listeners.Port -contains 3306)) {
        throw 'MySQL no responde en el puerto 3306. Inicia MySQL desde el panel de XAMPP y vuelve a ejecutar este archivo.'
    }

    $serverDirectory = Join-Path $PSScriptRoot 'servidor'
    $tomcatHome = Join-Path $serverDirectory 'apache-tomcat-9.0.124'
    $catalina = Join-Path $tomcatHome 'bin\catalina.bat'
    if (-not (Test-Path -LiteralPath $catalina -PathType Leaf)) {
        $tomcatZip = Join-Path $serverDirectory 'apache-tomcat-9.0.124-windows-x64.zip'
        Write-Host 'Preparando Tomcat 9 por primera vez...'
        Expand-Archive -LiteralPath $tomcatZip -DestinationPath $serverDirectory
    }

    $war = Join-Path $PSScriptRoot 'aplicacion\creditosBBB-web.war'
    Copy-Item -LiteralPath $war -Destination (Join-Path $tomcatHome 'webapps\creditosBBB-web.war') -Force

    # XAMPP trae el usuario root sin clave: basta con presionar Enter en las dos preguntas
    $usuario = Read-Host 'Usuario de MySQL (Enter = root)'
    if (-not $usuario.Trim()) {
        $usuario = 'root'
    }
    $password = Read-Host 'Clave de MySQL (Enter si no tiene, como en XAMPP)' -AsSecureString

    $env:JAVA_HOME = $javaHome
    $env:JRE_HOME = $javaHome
    $env:CATALINA_HOME = $tomcatHome
    $env:CATALINA_BASE = $tomcatHome
    $env:CREDITOS_DB_URL = 'jdbc:mysql://localhost:3306/creditos_bbb?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true&characterEncoding=UTF-8'
    $env:CREDITOS_DB_USER = $usuario.Trim()
    $env:CREDITOS_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $password).Password
    $password.Dispose()

    Write-Host ''
    Write-Host 'Cuando termine de arrancar, abre http://localhost:8080/creditosBBB-web/inicio'
    Write-Host 'Deja esta ventana abierta mientras usas la aplicacion.'
    & $catalina run
    exit $LASTEXITCODE
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
} finally {
    Remove-Item Env:CREDITOS_DB_PASSWORD -ErrorAction SilentlyContinue
}
