import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CartService } from '../../services/cart.service';
import { OrderService } from '../../services/order.service';
import { Cart, CartItem } from '../../models/cart.model';
import { PaymentMethod } from '../../models/order.model';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.css']
})
export class CartComponent implements OnInit {
  cart: Cart | null = null;
  shippingAddress = '';
  paymentMethod: PaymentMethod = PaymentMethod.CREDIT_CARD;
  paymentMethods = Object.values(PaymentMethod);
  submitting = false;

  constructor(
    private cartService: CartService,
    private orderService: OrderService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.cartService.cart$.subscribe(cart => {
      this.cart = cart;
    });
  }

  updateQuantity(item: CartItem, quantity: number): void {
    this.cartService.updateQuantity(item.product.id, quantity);
  }

  removeItem(item: CartItem): void {
    if (confirm(`Remove ${item.product.name} from cart?`)) {
      this.cartService.removeFromCart(item.product.id);
    }
  }

  checkout(): void {
    if (!this.cart || this.cart.items.length === 0) {
      alert('Your cart is empty');
      return;
    }

    if (!this.shippingAddress || this.shippingAddress.length < 10) {
      alert('Please enter a valid shipping address');
      return;
    }

    this.submitting = true;

    const orderData = {
      userId: 1,
      items: this.cart.items.map(item => ({
        productId: item.product.id,
        quantity: item.quantity
      })),
      paymentMethod: this.paymentMethod,
      shippingAddress: this.shippingAddress
    };

    this.orderService.createOrder(orderData).subscribe({
      next: (order) => {
        alert(`Order placed successfully! Order Number: ${order.orderNumber}`);
        this.cartService.clearCart();
        this.router.navigate(['/orders']);
      },
      error: (err) => {
        alert('Failed to place order. Please try again.');
        console.error('Error creating order:', err);
        this.submitting = false;
      }
    });
  }
}
