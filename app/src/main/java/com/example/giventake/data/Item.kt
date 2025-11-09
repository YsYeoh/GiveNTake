package com.example.giventake.data

class Item {
    var name: String? = null
    var description: String? = null
    var status: String? = null
    var owner: String? = null
    var taker: String? = null
    var product_id: String? = null
    var image: String? = null

    constructor() {}
    constructor(
        name: String,
        description: String,
        status: String,
        owner: String,
        taker: String,
        product_id: String,
        image: String
    ) {
        this.name = name
        this.description = description
        this.status = status
        this.owner = owner
        this.taker = taker
        this.product_id = product_id
        this.image = image
    }
}