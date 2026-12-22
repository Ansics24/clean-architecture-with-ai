export interface OrderLine { menuItemId: string; quantity: number }
export interface Order { id: string; tableNumber: number; lines: OrderLine[]; totalPrice: number }