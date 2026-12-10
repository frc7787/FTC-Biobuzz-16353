package org.firstinspires.ftc.teamcode.control

import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.deadline
import com.pedropathing.ivy.groups.Groups.parallel
import com.pedropathing.ivy.groups.Groups.sequential
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.internal.system.Deadline
import org.firstinspires.ftc.teamcode.subsystems.Flywheel


class AutoCommands(partner: Boolean, bottom: Boolean, flywheel: Flywheel, velocity: Double = 2400.0, delay1: Double =  0.0, delay2: Double = 0.0, shoottime: Double = 200.0) {

}
val timer = ElapsedTime()
fun shoot(flywheel: Flywheel, velocity: Double, time: Double=200.0): Command =
    sequential(deadline(waitMs(time), flywheel.runWithVelocity(velocity)), flywheel.up()) //changed so flywheel goes up instead of stops. we will see

fun otherShootThree(flywheel: Flywheel, velocity: Double): Command =
    flywheel.shootThree(velocity).with(flywheel.periodic())


