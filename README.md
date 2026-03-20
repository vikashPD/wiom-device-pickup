# Wiom Device Pickup — Android Prototype

> Partner App module for picking up Net Box (WiFi router) devices from customers.

## Screens

| # | Screen | Description |
|---|--------|-------------|
| 1 | Control Dashboard | Dev tool — configure scan/OTP behavior |
| 2 | Ticket Details | Customer info, device details, timeline |
| 3 | Device Scanner | Simulated QR scanner with 3 failure modes |
| 4 | Photo Info | Instructions with correct/incorrect examples |
| 5 | Camera | CameraX capture with frame overlay |
| 6 | Photo Confirmation | Review captured photo |
| 7 | Condition Assessment | Device condition + adapter status |
| 8 | OTP Verification | 4-digit OTP (auto/manual) |
| 9 | Success | Pickup complete confirmation |
| 10 | Help Info | Alternate flow when scan fails 3x |
| 11 | Help Additional Info | Sticker ID close-up photo instructions |

## Flow
```
Dashboard → Ticket → Scanner → Photo Info → Camera → Confirm → Condition → OTP → Success
                         ↓ (fail 3x)
                    Help Info → Camera → Confirm → Additional Info → Camera → Confirm → Condition → ...
```

## Tech Stack
- **Kotlin** + XML layouts
- **CameraX** 1.3.1 for camera
- **Material Components** for theming
- **Min SDK** 26 | **Target SDK** 35

## Build
```bash
./gradlew assembleDebug
```

## Design System
- **Primary:** #D9008D (Wiom Pink)
- **Header:** #443152 (Dark Purple)
- **Surface:** #FAF9FC
- **Font:** Noto Sans (Regular, Bold, Semibold)
- **Language:** Hindi (Devanagari)

## Status
Prototype — simulated scanner, no backend integration.
