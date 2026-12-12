package org.firstinspires.ftc.teamcode.control

import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.deadline
import com.pedropathing.ivy.groups.Groups.sequential
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.teamcode.subsystems.Flipper
import org.firstinspires.ftc.teamcode.subsystems.Shooter


class AutoCommands(partner: Boolean, bottom: Boolean, shooter: Shooter, velocity: Double = 2400.0, delay1: Double =  0.0, delay2: Double = 0.0, shoottime: Double = 200.0) {

}
val timer = ElapsedTime()
fun shoot(shooter: Shooter, flipper: Flipper, velocity: Double, time: Double=200.0): Command =
    sequential(deadline(waitMs(time), shooter.runWithVelocity(velocity), sequential(waitMs(time/2), flipper.on())), shooter.off, flipper.off()) //changed so shooter goes up instead of stops. we will see

fun shoot(shooter: Shooter, velocity: Double, time: Double=200.0): Command =
    sequential(deadline(waitMs(time), shooter.runWithVelocity(velocity)), shooter.off) //changed so shooter goes up instead of stops. we will see


fun shootThree(shooter: Shooter, velocity: Double): Command =
    shooter.shootThree(velocity).with(shooter.periodic())