function validateOrder(order) {
    const errors = [];

    if (!order.orderId) {
        errors.push("Order ID is required");
    }

    if (!order.customerId) {
        errors.push("Customer ID is required");
    }

    if(!order.orderId){
    errors.push("Order Id is required");
    }

    if (order.orderType === "MOVE" && !order.fromAddressId) {
        errors.push("From Address ID is required");
    }


    return {
        valid: errors.length === 0,
        errors: errors
    };
}
