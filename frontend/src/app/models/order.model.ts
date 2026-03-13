export interface OrderDetail {
  id: number;
  productId: number;
  productName: string;
  cantitate: number;
  pretUnitar: number;
}

export interface Order {
  id: number;
  numeClient: string;
  dataComanda: string;
  items: OrderDetail[];
}

export interface OrderItemRequest {
  productId: number;
  cantitate: number;
}

export interface PlaceOrderRequest {
  numeClient: string;
  items: OrderItemRequest[];
}
