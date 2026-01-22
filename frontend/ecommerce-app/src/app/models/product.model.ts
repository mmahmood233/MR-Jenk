export interface Product {
  id: number;
  name: string;
  description: string;
  sku: string;
  price: number;
  category: ProductCategory;
  stockQuantity: number;
  brand: string;
  imageUrl?: string;
  status: ProductStatus;
  createdAt: string;
  updatedAt: string;
}

export enum ProductCategory {
  ELECTRONICS = 'ELECTRONICS',
  CLOTHING = 'CLOTHING',
  BOOKS = 'BOOKS',
  HOME_APPLIANCES = 'HOME_APPLIANCES',
  SPORTS = 'SPORTS',
  TOYS = 'TOYS',
  BEAUTY = 'BEAUTY',
  FOOD = 'FOOD',
  FURNITURE = 'FURNITURE',
  OTHER = 'OTHER'
}

export enum ProductStatus {
  AVAILABLE = 'AVAILABLE',
  OUT_OF_STOCK = 'OUT_OF_STOCK',
  DISCONTINUED = 'DISCONTINUED',
  COMING_SOON = 'COMING_SOON'
}
