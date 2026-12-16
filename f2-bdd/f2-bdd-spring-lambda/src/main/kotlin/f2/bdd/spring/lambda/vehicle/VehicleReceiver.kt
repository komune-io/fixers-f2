package f2.bdd.spring.lambda.vehicle

import f2.bdd.spring.autoconfigure.utils.ConsumerReceiver

class VehicleReceiver(
    override val items: MutableList<Vehicle> = mutableListOf()
) : ConsumerReceiver<Vehicle>
