Add-Type -AssemblyName System.Drawing

$resDir = "C:\Users\Thinkpad X1\Downloads\Gym\app\src\main\res"
$densities = @{
    "mipmap-mdpi" = 48
    "mipmap-hdpi" = 72
    "mipmap-xhdpi" = 96
    "mipmap-xxhdpi" = 144
    "mipmap-xxxhdpi" = 192
}

$darkBgColor = [System.Drawing.Color]::FromArgb(255, 10, 11, 14)       #0A0B0E
$whiteColor  = [System.Drawing.Color]::FromArgb(255, 249, 250, 251)   #F9FAFB
$limeColor   = [System.Drawing.Color]::FromArgb(255, 34, 197, 94)      #22C55E

foreach ($folderName in $densities.Keys) {
    [float]$size = $densities[$folderName]
    $targetDir = Join-Path $resDir $folderName
    if (-not (Test-Path $targetDir)) {
        New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
    }

    [float]$scale = $size / 108.0

    # 1. Square icon
    $bmpSquare = New-Object System.Drawing.Bitmap([int]$size, [int]$size)
    $gSquare = [System.Drawing.Graphics]::FromImage($bmpSquare)
    $gSquare.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $gSquare.Clear($darkBgColor)

    [System.Drawing.PointF[]]$outerPoints = @(
        (New-Object System.Drawing.PointF((54.0 * $scale), (24.0 * $scale))),
        (New-Object System.Drawing.PointF((81.0 * $scale), (39.6 * $scale))),
        (New-Object System.Drawing.PointF((81.0 * $scale), (68.4 * $scale))),
        (New-Object System.Drawing.PointF((54.0 * $scale), (84.0 * $scale))),
        (New-Object System.Drawing.PointF((27.0 * $scale), (68.4 * $scale))),
        (New-Object System.Drawing.PointF((27.0 * $scale), (39.6 * $scale)))
    )

    [System.Drawing.PointF[]]$innerPoints = @(
        (New-Object System.Drawing.PointF((54.0 * $scale), (30.9 * $scale))),
        (New-Object System.Drawing.PointF((75.0 * $scale), (42.9 * $scale))),
        (New-Object System.Drawing.PointF((75.0 * $scale), (65.1 * $scale))),
        (New-Object System.Drawing.PointF((54.0 * $scale), (77.1 * $scale))),
        (New-Object System.Drawing.PointF((33.0 * $scale), (65.1 * $scale))),
        (New-Object System.Drawing.PointF((33.0 * $scale), (42.9 * $scale)))
    )

    $pathHex = New-Object System.Drawing.Drawing2D.GraphicsPath
    $pathHex.AddPolygon($outerPoints)
    $pathHex.AddPolygon($innerPoints)

    $whiteBrush = New-Object System.Drawing.SolidBrush($whiteColor)
    $limeBrush = New-Object System.Drawing.SolidBrush($limeColor)

    $gSquare.FillPath($whiteBrush, $pathHex)
    $gSquare.FillRectangle($limeBrush, [float](51.0 * $scale), [float](39.0 * $scale), [float](6.0 * $scale), [float](30.0 * $scale))
    $gSquare.FillRectangle($limeBrush, [float](39.0 * $scale), [float](51.0 * $scale), [float](30.0 * $scale), [float](6.0 * $scale))

    $launcherPath = Join-Path $targetDir "ic_launcher.png"
    $bmpSquare.Save($launcherPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $gSquare.Dispose()
    $bmpSquare.Dispose()

    # 2. Round icon
    $bmpRound = New-Object System.Drawing.Bitmap([int]$size, [int]$size)
    $gRound = [System.Drawing.Graphics]::FromImage($bmpRound)
    $gRound.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $gRound.Clear([System.Drawing.Color]::Transparent)

    $circlePath = New-Object System.Drawing.Drawing2D.GraphicsPath
    $circlePath.AddEllipse(0.0, 0.0, ($size - 1.0), ($size - 1.0))
    $bgBrush = New-Object System.Drawing.SolidBrush($darkBgColor)
    $gRound.FillPath($bgBrush, $circlePath)

    $gRound.FillPath($whiteBrush, $pathHex)
    $gRound.FillRectangle($limeBrush, [float](51.0 * $scale), [float](39.0 * $scale), [float](6.0 * $scale), [float](30.0 * $scale))
    $gRound.FillRectangle($limeBrush, [float](39.0 * $scale), [float](51.0 * $scale), [float](30.0 * $scale), [float](6.0 * $scale))

    $roundPath = Join-Path $targetDir "ic_launcher_round.png"
    $bmpRound.Save($roundPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $gRound.Dispose()
    $bmpRound.Dispose()

    $whiteBrush.Dispose()
    $limeBrush.Dispose()
    $bgBrush.Dispose()
    $pathHex.Dispose()
    $circlePath.Dispose()
}

Write-Output "SUCCESS: Raster fallback PNG mipmaps successfully generated."
