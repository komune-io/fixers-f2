package f2.bdd.spring.lambda.single

import f2.bdd.spring.autoconfigure.utils.ConsumerReceiver

class StringConsumerReceiver(
    override val items: MutableList<String> = mutableListOf()
    ) : ConsumerReceiver<String>
