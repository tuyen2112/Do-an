import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { Card, Button, Row, Col, Descriptions, InputNumber, Spin, message, Image } from 'antd';
import { ShoppingCartOutlined, StarOutlined, HeartOutlined, ShareAltOutlined } from '@ant-design/icons';
import { useDispatch } from 'react-redux';
import { addToCart } from '../features/cart/cartSlice';
import productService from '../services/productService';

const ProductDetailPage = () => {
  const { id } = useParams();
  const dispatch = useDispatch();
  const [product, setProduct] = useState(null);
  const [loading, setLoading] = useState(true);
  const [quantity, setQuantity] = useState(1);

  useEffect(() => {
    fetchProduct();
  }, [id]);

  const fetchProduct = async () => {
    setLoading(true);
    try {
      const response = await productService.getProductById(id);
      setProduct(response);
    } catch (error) {
      console.error('Error fetching product:', error);
      message.error('Failed to load product details');
    } finally {
      setLoading(false);
    }
  };

  const handleAddToCart = () => {
    if (product) {
      dispatch(addToCart({
        id: product.id,
        name: product.name,
        price: product.price,
        image: product.image,
        type: 'product',
        quantity: quantity,
      }));
      message.success('Product added to cart!');
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <Spin size="large" />
      </div>
    );
  }

  if (!product) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <h2 className="text-2xl font-bold text-gray-900 mb-4">Product not found</h2>
          <p className="text-gray-600">The product you're looking for doesn't exist.</p>
        </div>
      </div>
    );
  }

  const images = [
    product.image,
    'https://via.placeholder.com/400x400?text=Product+Image+2',
    'https://via.placeholder.com/400x400?text=Product+Image+3',
    'https://via.placeholder.com/400x400?text=Product+Image+4',
  ];

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <Row gutter={[48, 24]}>
          {/* Product Images */}
          <Col xs={24} lg={12}>
            <Card className="shadow-sm">
              <Image.PreviewGroup>
                <Image
                  src={product.image || 'https://via.placeholder.com/600x600'}
                  alt={product.name}
                  className="w-full rounded-lg"
                />
              </Image.PreviewGroup>
              
              {/* Thumbnail Gallery */}
              <div className="mt-4 flex space-x-2">
                {images.map((img, index) => (
                  <Image
                    key={index}
                    src={img}
                    alt={`${product.name} ${index + 1}`}
                    width={80}
                    height={80}
                    className="rounded cursor-pointer border-2 border-gray-200 hover:border-pink-400"
                  />
                ))}
              </div>
            </Card>
          </Col>

          {/* Product Info */}
          <Col xs={24} lg={12}>
            <div className="space-y-6">
              {/* Product Title & Rating */}
              <div>
                <h1 className="text-3xl font-bold text-gray-900 mb-2">{product.name}</h1>
                <div className="flex items-center space-x-4 mb-4">
                  <div className="flex items-center">
                    <StarOutlined className="text-yellow-400 mr-1" />
                    <StarOutlined className="text-yellow-400 mr-1" />
                    <StarOutlined className="text-yellow-400 mr-1" />
                    <StarOutlined className="text-yellow-400 mr-1" />
                    <StarOutlined className="text-yellow-400 mr-2" />
                    <span className="text-gray-600">4.5 (128 reviews)</span>
                  </div>
                  <span className="text-gray-400">|</span>
                  <span className="text-gray-600">SKU: {product.id}</span>
                </div>
              </div>

              {/* Price */}
              <div>
                <span className="text-3xl font-bold text-pink-600">${product.price}</span>
                {product.originalPrice && product.originalPrice > product.price && (
                  <span className="text-lg text-gray-400 line-through ml-2">
                    ${product.originalPrice}
                  </span>
                )}
              </div>

              {/* Description */}
              <div>
                <h3 className="text-lg font-semibold text-gray-900 mb-2">Description</h3>
                <p className="text-gray-600 leading-relaxed">{product.description}</p>
              </div>

              {/* Product Details */}
              <div>
                <Descriptions title="Product Details" column={1} bordered>
                  <Descriptions.Item label="Category">
                    {product.category || 'Beauty'}
                  </Descriptions.Item>
                  <Descriptions.Item label="Brand">
                    {product.brand || 'Beauty Salon'}
                  </Descriptions.Item>
                  <Descriptions.Item label="Availability">
                    <span className="text-green-600 font-medium">In Stock</span>
                  </Descriptions.Item>
                  <Descriptions.Item label="Weight">
                    {product.weight || '100g'}
                  </Descriptions.Item>
                </Descriptions>
              </div>

              {/* Quantity & Add to Cart */}
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Quantity
                  </label>
                  <InputNumber
                    min={1}
                    max={99}
                    value={quantity}
                    onChange={setQuantity}
                    className="w-24"
                  />
                </div>

                <div className="flex space-x-4">
                  <Button
                    type="primary"
                    size="large"
                    icon={<ShoppingCartOutlined />}
                    onClick={handleAddToCart}
                    className="flex-1 bg-pink-600 border-pink-600 hover:bg-pink-700"
                  >
                    Add to Cart
                  </Button>
                  <Button
                    size="large"
                    icon={<HeartOutlined />}
                    className="border-gray-300"
                  />
                  <Button
                    size="large"
                    icon={<ShareAltOutlined />}
                    className="border-gray-300"
                  />
                </div>
              </div>

              {/* Additional Info */}
              <div className="bg-gray-50 p-4 rounded-lg">
                <h4 className="font-semibold text-gray-900 mb-2">What's included:</h4>
                <ul className="text-sm text-gray-600 space-y-1">
                  <li>• Free shipping on orders over $50</li>
                  <li>• 30-day return policy</li>
                  <li>• Authentic product guarantee</li>
                  <li>• Customer support</li>
                </ul>
              </div>
            </div>
          </Col>
        </Row>

        {/* Additional Sections */}
        <div className="mt-16">
          {/* How to Use */}
          <Card title="How to Use" className="mb-8">
            <div className="prose max-w-none">
              <p className="text-gray-600">
                {product.usageInstructions || 
                  "Apply a small amount to clean, dry skin. Gently massage in circular motions until fully absorbed. Use twice daily for best results."}
              </p>
            </div>
          </Card>

          {/* Ingredients */}
          <Card title="Ingredients" className="mb-8">
            <div className="prose max-w-none">
              <p className="text-gray-600">
                {product.ingredients || 
                  "Aqua, Glycerin, Dimethicone, Cetearyl Alcohol, Stearic Acid, Glyceryl Stearate, PEG-100 Stearate, Phenoxyethanol, Caprylyl Glycol, Xanthan Gum, Disodium EDTA, Fragrance."}
              </p>
            </div>
          </Card>

          {/* Reviews Section */}
          <Card title="Customer Reviews">
            <div className="text-center py-8">
              <p className="text-gray-600">Reviews coming soon...</p>
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default ProductDetailPage; 