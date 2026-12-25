param([Parameter(Mandatory=$true)][ValidateSet("0.9.12","0.9.13")][string]$Version,
      [Parameter(Mandatory=$true)][string]$Scenario,
      [int]$Trial=1, [string]$OutputDir="InkoraBenchmarks")
$ErrorActionPreference="Stop"
if (!(Get-Command adb -ErrorAction SilentlyContinue)) { throw "ADB is not on PATH" }
$device = (& adb get-state).Trim()
if ($device -ne "device") { throw "Connect and authorize one Android device." }
$pkg="com.inkora.app"
$info = (& adb shell dumpsys package $pkg) -join "`n"
if ($info -notmatch "versionName=$([regex]::Escape($Version))($|\s)") { throw "Installed version does not match $Version" }
$safe=$Scenario -replace '[^a-zA-Z0-9_-]','_'
$dir=Join-Path $OutputDir "$Version-$safe-trial$Trial"
if(Test-Path $dir){ throw "Trial directory already exists. Choose another trial number." }
New-Item -ItemType Directory -Path $dir | Out-Null
& adb shell wm size | Out-File "$dir/display-size.txt"
& adb shell wm density | Out-File "$dir/display-density.txt"
& adb shell dumpsys display | Out-File "$dir/display.txt"
& adb shell settings get global window_animation_scale | Out-File "$dir/window-animation.txt"
& adb shell settings get global transition_animation_scale | Out-File "$dir/transition-animation.txt"
& adb shell settings get global animator_duration_scale | Out-File "$dir/animator-duration.txt"
& adb shell dumpsys meminfo $pkg | Out-File "$dir/mem-before.txt"
Read-Host "Open the same test document and zoom, then press Enter to reset counters"
& adb shell dumpsys gfxinfo $pkg reset | Out-File "$dir/reset.txt"
$start=Get-Date
Read-Host "Perform $Scenario with the agreed workload and duration. Press Enter immediately after finishing"
$elapsed=(Get-Date)-$start
& adb shell dumpsys gfxinfo $pkg | Out-File "$dir/gfxinfo.txt"
& adb shell dumpsys gfxinfo $pkg framestats | Out-File "$dir/framestats.txt"
& adb shell dumpsys meminfo $pkg | Out-File "$dir/mem-after.txt"
"Version=$Version; Scenario=$Scenario; Trial=$Trial; Seconds=$($elapsed.TotalSeconds)" | Out-File "$dir/run.txt"
Write-Host "Saved real device statistics to $dir. No display or device settings changed."
