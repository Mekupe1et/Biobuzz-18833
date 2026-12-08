package org.firstinspires.ftc.teamcode.subsystems.turret

import com.pedropathing.math.Vector
import com.pedropathing.math.Vector2D


interface TurretVars {
    //TODO: add servo range and pos for both turrets
    var servoRange: Double
    var rotationPred: Double
    var runTurret: Boolean
    var turretPos: Vector2D
    var servoOffset: Double
    var targetPosition: Double
}