# Calculator2

A Jetpack Compose calculator UI inspired by the provided reference design.

## What is implemented

- Circular keypad buttons with press feedback (scale + elevation change)
- Bottom panel layout with rounded top corners
- Tall `=` button that spans two rows
- Improved calculator behavior:
  - digits and decimal input
  - `+`, `-`, `x`, `/`, `=`
  - repeated `=` uses the last operand
  - continuous operators replace the pending one (for example: `8 + - 3 = 5`)
  - divide-by-zero enters a safe `Error` state
  - `%`, `C`, `DEL`
  - memory keys: `MC`, `MR`, `M+`, `M-`
- History features:
  - open/close history panel in the display area
  - each completed expression is recorded as `expression = result`
  - tap any history item to restore it to the input box
  - clear all history records with one tap

## Main files

- `app/src/main/java/com/example/calculator2/MainActivity.kt`
- `app/src/main/java/com/example/calculator2/ui/calculator/CalculatorScreen.kt`
- `app/src/main/java/com/example/calculator2/ui/calculator/CalculatorEngine.kt`
- `app/src/test/java/com/example/calculator2/CalculatorEngineTest.kt`

## Run locally

```powershell
Set-Location "D:\Personal_Data\Coding\Calculator2"
.\gradlew.bat :app:assembleDebug
```

## Validate

```powershell
Set-Location "D:\Personal_Data\Coding\Calculator2"
.\gradlew.bat :app:compileDebugKotlin
.\gradlew.bat :app:testDebugUnitTest
```

