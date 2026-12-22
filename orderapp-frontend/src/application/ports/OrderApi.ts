import type { Order, OrderLine } from "../../domain/order";

export interface OrderApi {

      submitOrder(tableNumber: number, lines: OrderLine[]): Promise<Order>;

}