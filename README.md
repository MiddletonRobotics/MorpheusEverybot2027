# Morpheus Everybot 2027

Robot code for BIOBUZZ's 2026–2027 robot, a modified Robonauts FTC Everybot.
It's built on FTC SDK v12.0 with SolversLib (command-based) and Panels (live tuning).
All team code is in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`.

## Robot configuration (Driver Station)

| Name            | Device                               |
|-----------------|--------------------------------------|
| `frontLeft`     | Drive motor (goBILDA 5203, 435 RPM)  |
| `backLeft`      | Drive motor (goBILDA 5203, 435 RPM)  |
| `frontRight`    | Drive motor (goBILDA 5203, 435 RPM)  |
| `backRight`     | Drive motor (goBILDA 5203, 435 RPM)  |
| `intake`        | Intake motor (goBILDA, 435 RPM)      |
| `leftCatapult`  | Catapult motor (goBILDA, 312 RPM)    |
| `rightCatapult` | Catapult motor (goBILDA, 312 RPM)    |

## Controls (gamepad 1)

| Input         | Action                       |
|---------------|------------------------------|
| Left stick    | Drive / strafe               |
| Right stick X | Turn                         |
| LT            | Intake in                    |
| LB            | Intake out                   |
| RT            | Shoot (4 balls)              |
| Y             | Shoot (3 balls)              |
| B             | Shoot (2 balls)              |
| A             | Shoot (1 ball)               |
| RB (hold)     | Pull catapult down           |

## Tuning

The catapult values in `subsystems/Catapult.java` (`SHOOT_1`–`SHOOT_4`, `RETURN_POWER`,
`LAUNCH_MS`, `RETURN_MS`) are `@Configurable`, so you can live-tune them from **Panels**
while the robot runs. The starting values came from the stock Everybot's 223 RPM motors
and must be retuned for our 312 RPM motors. Copy the final values back into the code,
because changes made in Panels are lost on restart.

`LeaveAuto`'s `DRIVE_POWER` and `DRIVE_MS` can also be tuned from Panels.

## Building

```bash
./gradlew :TeamCode:assembleDebug
```
