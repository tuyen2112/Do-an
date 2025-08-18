import React, { useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { Card, Button, InputNumber, Input, Row, Col, Divider, Empty, message, Modal } from 'antd';
import { DeleteOutlined, ShoppingOutlined, ArrowLeftOutlined, GiftOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { removeFromCart, updateQuantity, clearCart } from '../features/cart/cartSlice';

const { Search } = Input;

const CartPage = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { items, total, itemCount } = useSelector((state) => state.cart);
  const { isAuthenticated } = useSelector((state) => state.auth);
  
  const [discountCode, setDiscountCode] = useState('');
  const [discountApplied, setDiscountApplied] = useState(false);
  const [discountAmount, setDiscountAmount] = useState(0);
  const [checkoutModalVisible, setCheckoutModalVisible] = useState(false);

  const handleQuantityChange = (itemId, itemType, quantity) => {
    dispatch(updateQuantity({ id: itemId, type: itemType, quantity }));
  };

  const handleRemoveItem = (itemId, itemType) => {
    dispatch(removeFromCart({ id: itemId, type: itemType }));
    message.success('Item removed from cart');
  };

  const handleClearCart = () => {
    Modal.confirm({
      title: 'Clear Cart',
      content: 'Are you sure you want to remove all items from your cart?',
      onOk() {
        dispatch(clearCart());
        message.success('Cart cleared');
      },
    });
  };

  const handleApplyDiscount = () => {
    if (!discountCode.trim()) {
      message.error('Please enter a discount code');
      return;
    }
    
    // Mock discount logic - in real app, this would call an API
    if (discountCode.toLowerCase() === 'welcome10') {
      const discount = total * 0.1; // 10% discount
      setDiscountAmount(discount);
      setDiscountApplied(true);
      message.success('Discount code applied! 10% off');
    } else {
      message.error('Invalid discount code');
    }
  };

  const handleCheckout = () => {
    if (!isAuthenticated) {
      message.warning('Please login to continue with checkout');
      navigate('/login');
      return;
    }
    setCheckoutModalVisible(true);
  };

  const finalTotal = total - discountAmount;
  const shippingCost = total > 50 ? 0 : 10; // Free shipping over $50
  const grandTotal = finalTotal + shippingCost;

  if (items.length === 0) {
    return (
      <div className="min-h-screen bg-gray-50 py-8">
        <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
          <Empty
            image={<ShoppingOutlined style={{ fontSize: 64, color: '#d9d9d9' }} />}
            description="Your cart is empty"
            className="my-16"
          >
            <Link to="/products">
              <Button type="primary" size="large" className="bg-pink-600 border-pink-600">
                Start Shopping
              </Button>
            </Link>
          </Empty>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="mb-8">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-gray-900">Shopping Cart</h1>
              <p className="text-gray-600 mt-2">{itemCount} items in your cart</p>
            </div>
            <Link to="/products">
              <Button icon={<ArrowLeftOutlined />} className="border-gray-300">
                Continue Shopping
              </Button>
            </Link>
          </div>
        </div>

        <Row gutter={[32, 24]}>
          {/* Cart Items */}
          <Col xs={24} lg={16}>
            <Card className="shadow-sm">
              <div className="flex justify-between items-center mb-6">
                <h2 className="text-xl font-semibold">Cart Items</h2>
                <Button
                  type="text"
                  danger
                  onClick={handleClearCart}
                  className="text-red-600"
                >
                  Clear Cart
                </Button>
              </div>

              <div className="space-y-4">
                {items.map((item) => (
                  <div key={`${item.id}-${item.type}`} className="border-b border-gray-200 pb-4 last:border-b-0">
                    <Row gutter={[16, 16]} align="middle">
                      <Col xs={24} sm={4}>
                        <img
                          src={item.image || 'https://via.placeholder.com/100x100'}
                          alt={item.name}
                          className="w-full h-24 object-cover rounded"
                        />
                      </Col>
                      <Col xs={24} sm={8}>
                        <div>
                          <h3 className="font-medium text-gray-900">{item.name}</h3>
                          <p className="text-sm text-gray-500 capitalize">{item.type}</p>
                          <p className="text-pink-600 font-semibold">${item.price}</p>
                        </div>
                      </Col>
                      <Col xs={12} sm={4}>
                        <InputNumber
                          min={1}
                          max={99}
                          value={item.quantity}
                          onChange={(value) => handleQuantityChange(item.id, item.type, value)}
                          className="w-full"
                        />
                      </Col>
                      <Col xs={8} sm={4}>
                        <p className="font-semibold text-gray-900">
                          ${(item.price * item.quantity).toFixed(2)}
                        </p>
                      </Col>
                      <Col xs={4} sm={4}>
                        <Button
                          type="text"
                          danger
                          icon={<DeleteOutlined />}
                          onClick={() => handleRemoveItem(item.id, item.type)}
                        />
                      </Col>
                    </Row>
                  </div>
                ))}
              </div>
            </Card>
          </Col>

          {/* Order Summary */}
          <Col xs={24} lg={8}>
            <Card className="shadow-sm">
              <h2 className="text-xl font-semibold mb-6">Order Summary</h2>
              
              {/* Discount Code */}
              <div className="mb-6">
                <div className="flex space-x-2 mb-2">
                  <Search
                    placeholder="Enter discount code"
                    value={discountCode}
                    onChange={(e) => setDiscountCode(e.target.value)}
                    onSearch={handleApplyDiscount}
                    enterButton={
                      <Button icon={<GiftOutlined />} className="bg-pink-600 border-pink-600">
                        Apply
                      </Button>
                    }
                  />
                </div>
                {discountApplied && (
                  <p className="text-green-600 text-sm">Discount applied: -${discountAmount.toFixed(2)}</p>
                )}
              </div>

              {/* Summary Details */}
              <div className="space-y-3">
                <div className="flex justify-between">
                  <span className="text-gray-600">Subtotal ({itemCount} items)</span>
                  <span className="font-medium">${total.toFixed(2)}</span>
                </div>
                
                {discountApplied && (
                  <div className="flex justify-between text-green-600">
                    <span>Discount</span>
                    <span>-${discountAmount.toFixed(2)}</span>
                  </div>
                )}
                
                <div className="flex justify-between">
                  <span className="text-gray-600">Shipping</span>
                  <span className="font-medium">
                    {shippingCost === 0 ? 'Free' : `$${shippingCost.toFixed(2)}`}
                  </span>
                </div>
                
                <Divider />
                
                <div className="flex justify-between text-lg font-bold">
                  <span>Total</span>
                  <span className="text-pink-600">${grandTotal.toFixed(2)}</span>
                </div>
              </div>

              {/* Checkout Button */}
              <Button
                type="primary"
                size="large"
                onClick={handleCheckout}
                className="w-full mt-6 bg-pink-600 border-pink-600 hover:bg-pink-700"
                disabled={items.length === 0}
              >
                Proceed to Checkout
              </Button>

              {/* Additional Info */}
              <div className="mt-6 text-sm text-gray-500">
                <p>• Free shipping on orders over $50</p>
                <p>• 30-day return policy</p>
                <p>• Secure checkout</p>
              </div>
            </Card>
          </Col>
        </Row>
      </div>

      {/* Checkout Modal */}
      <Modal
        title="Checkout"
        open={checkoutModalVisible}
        onCancel={() => setCheckoutModalVisible(false)}
        footer={null}
        width={800}
      >
        <div className="text-center py-8">
          <h3 className="text-lg font-semibold mb-4">Checkout functionality coming soon!</h3>
          <p className="text-gray-600 mb-6">
            This would include shipping information, payment methods, and order confirmation.
          </p>
          <div className="space-y-4">
            <Button
              type="primary"
              onClick={() => setCheckoutModalVisible(false)}
              className="bg-pink-600 border-pink-600"
            >
              Close
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  );
};

export default CartPage; 