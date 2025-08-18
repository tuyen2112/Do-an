import React, { useState, useEffect } from 'react';
import { Card, Input, Select, Button, Row, Col, Pagination, Spin, Empty } from 'antd';
import { SearchOutlined, ShoppingCartOutlined, StarOutlined } from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import { addToCart } from '../features/cart/cartSlice';
import productService from '../services/productService';

const { Search } = Input;
const { Option } = Select;
const { Meta } = Card;

const ProductListPage = () => {
  const dispatch = useDispatch();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [pagination, setPagination] = useState({
    current: 1,
    pageSize: 12,
    total: 0,
  });
  const [filters, setFilters] = useState({
    search: '',
    category: '',
    brand: '',
    sortBy: 'name',
    sortOrder: 'asc',
  });

  useEffect(() => {
    fetchProducts();
  }, [pagination.current, filters]);

  const fetchProducts = async () => {
    setLoading(true);
    try {
      const params = {
        page: pagination.current - 1,
        size: pagination.pageSize,
        search: filters.search,
        category: filters.category,
        brand: filters.brand,
        sort: `${filters.sortBy},${filters.sortOrder}`,
      };

      const response = await productService.getAllProducts(params);
      setProducts(response.content || []);
      setPagination(prev => ({
        ...prev,
        total: response.totalElements,
      }));
    } catch (error) {
      console.error('Error fetching products:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (value) => {
    setFilters(prev => ({ ...prev, search: value }));
    setPagination(prev => ({ ...prev, current: 1 }));
  };

  const handleFilterChange = (key, value) => {
    setFilters(prev => ({ ...prev, [key]: value }));
    setPagination(prev => ({ ...prev, current: 1 }));
  };

  const handlePageChange = (page) => {
    setPagination(prev => ({ ...prev, current: page }));
  };

  const handleAddToCart = (product) => {
    dispatch(addToCart({
      id: product.id,
      name: product.name,
      price: product.price,
      image: product.image,
      type: 'product',
    }));
  };

  const categories = ['Skincare', 'Makeup', 'Hair Care', 'Fragrance', 'Tools'];
  const brands = ['L\'Oreal', 'MAC', 'Nivea', 'Neutrogena', 'Maybelline'];

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-4">Our Products</h1>
          <p className="text-gray-600">Discover our collection of premium beauty products</p>
        </div>

        {/* Filters */}
        <div className="bg-white p-6 rounded-lg shadow-sm mb-8">
          <Row gutter={[16, 16]} align="middle">
            <Col xs={24} sm={12} md={6}>
              <Search
                placeholder="Search products..."
                onSearch={handleSearch}
                prefix={<SearchOutlined />}
                allowClear
              />
            </Col>
            <Col xs={24} sm={12} md={4}>
              <Select
                placeholder="Category"
                value={filters.category}
                onChange={(value) => handleFilterChange('category', value)}
                allowClear
                className="w-full"
              >
                {categories.map(category => (
                  <Option key={category} value={category}>{category}</Option>
                ))}
              </Select>
            </Col>
            <Col xs={24} sm={12} md={4}>
              <Select
                placeholder="Brand"
                value={filters.brand}
                onChange={(value) => handleFilterChange('brand', value)}
                allowClear
                className="w-full"
              >
                {brands.map(brand => (
                  <Option key={brand} value={brand}>{brand}</Option>
                ))}
              </Select>
            </Col>
            <Col xs={24} sm={12} md={4}>
              <Select
                placeholder="Sort by"
                value={filters.sortBy}
                onChange={(value) => handleFilterChange('sortBy', value)}
                className="w-full"
              >
                <Option value="name">Name</Option>
                <Option value="price">Price</Option>
                <Option value="createdAt">Newest</Option>
              </Select>
            </Col>
            <Col xs={24} sm={12} md={4}>
              <Select
                placeholder="Order"
                value={filters.sortOrder}
                onChange={(value) => handleFilterChange('sortOrder', value)}
                className="w-full"
              >
                <Option value="asc">Ascending</Option>
                <Option value="desc">Descending</Option>
              </Select>
            </Col>
          </Row>
        </div>

        {/* Products Grid */}
        {loading ? (
          <div className="flex justify-center items-center h-64">
            <Spin size="large" />
          </div>
        ) : products.length === 0 ? (
          <Empty
            description="No products found"
            className="my-16"
          />
        ) : (
          <>
            <Row gutter={[24, 24]}>
              {products.map((product) => (
                <Col xs={24} sm={12} lg={8} xl={6} key={product.id}>
                  <Card
                    hoverable
                    cover={
                      <img
                        alt={product.name}
                        src={product.image || 'https://via.placeholder.com/300x300'}
                        className="h-64 object-cover"
                      />
                    }
                    actions={[
                      <Link to={`/products/${product.id}`} key="view">
                        <Button type="link">View Details</Button>
                      </Link>,
                      <Button
                        type="primary"
                        icon={<ShoppingCartOutlined />}
                        onClick={() => handleAddToCart(product)}
                        className="bg-pink-600 border-pink-600"
                        key="cart"
                      >
                        Add to Cart
                      </Button>,
                    ]}
                  >
                    <Meta
                      title={product.name}
                      description={
                        <div>
                          <p className="text-gray-600 mb-2 line-clamp-2">
                            {product.description}
                          </p>
                          <div className="flex justify-between items-center">
                            <span className="text-pink-600 font-bold text-lg">
                              ${product.price}
                            </span>
                            <div className="flex items-center">
                              <StarOutlined className="text-yellow-400 mr-1" />
                              <span className="text-sm text-gray-500">4.5</span>
                            </div>
                          </div>
                          {product.category && (
                            <div className="mt-2">
                              <span className="text-xs bg-gray-100 text-gray-600 px-2 py-1 rounded">
                                {product.category}
                              </span>
                            </div>
                          )}
                        </div>
                      }
                    />
                  </Card>
                </Col>
              ))}
            </Row>

            {/* Pagination */}
            <div className="flex justify-center mt-8">
              <Pagination
                current={pagination.current}
                total={pagination.total}
                pageSize={pagination.pageSize}
                onChange={handlePageChange}
                showSizeChanger={false}
                showQuickJumper
                showTotal={(total, range) =>
                  `${range[0]}-${range[1]} of ${total} products`
                }
              />
            </div>
          </>
        )}
      </div>
    </div>
  );
};

export default ProductListPage; 