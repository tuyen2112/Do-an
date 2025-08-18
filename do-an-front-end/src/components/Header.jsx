import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useSelector, useDispatch } from 'react-redux';
import { Button, Dropdown, Badge, Avatar } from 'antd';
import { ShoppingCartOutlined, UserOutlined, BellOutlined, LogoutOutlined } from '@ant-design/icons';
import { logout } from '../features/auth/authSlice';

const Header = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { isAuthenticated, user } = useSelector((state) => state.auth);
  const { itemCount } = useSelector((state) => state.cart);
  const { unreadCount } = useSelector((state) => state.notification);
  const [current, setCurrent] = useState('home');

  const handleLogout = () => {
    dispatch(logout());
    navigate('/');
  };

  const userMenuItems = [
    {
      key: 'profile',
      label: <Link to="/customer/dashboard">Dashboard</Link>,
    },
    {
      key: 'logout',
      label: (
        <span onClick={handleLogout}>
          <LogoutOutlined /> Logout
        </span>
      ),
    },
  ];

  const navItems = [
    { key: 'home', label: 'Home', path: '/' },
    { key: 'services', label: 'Services', path: '/services' },
    { key: 'products', label: 'Products', path: '/products' },
    { key: 'about', label: 'About', path: '/about' },
    { key: 'contact', label: 'Contact', path: '/contact' },
  ];

  return (
    <header className="bg-white shadow-md sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          {/* Logo */}
          <div className="flex-shrink-0">
            <Link to="/" className="text-2xl font-bold text-pink-600">
              Beauty Salon
            </Link>
          </div>

          {/* Navigation */}
          <nav className="hidden md:flex space-x-8">
            {navItems.map((item) => (
              <Link
                key={item.key}
                to={item.path}
                className={`text-gray-700 hover:text-pink-600 px-3 py-2 rounded-md text-sm font-medium ${
                  current === item.key ? 'text-pink-600' : ''
                }`}
                onClick={() => setCurrent(item.key)}
              >
                {item.label}
              </Link>
            ))}
          </nav>

          {/* Right side */}
          <div className="flex items-center space-x-4">
            {/* Cart */}
            <Link to="/cart" className="relative">
              <Badge count={itemCount} showZero={false}>
                <ShoppingCartOutlined className="text-2xl text-gray-700 hover:text-pink-600" />
              </Badge>
            </Link>

            {/* Notifications */}
            {isAuthenticated && (
              <Link to="/notifications" className="relative">
                <Badge count={unreadCount} showZero={false}>
                  <BellOutlined className="text-2xl text-gray-700 hover:text-pink-600" />
                </Badge>
              </Link>
            )}

            {/* User menu */}
            {isAuthenticated ? (
              <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
                <div className="flex items-center space-x-2 cursor-pointer">
                  <Avatar icon={<UserOutlined />} />
                  <span className="text-gray-700">{user?.username || 'User'}</span>
                </div>
              </Dropdown>
            ) : (
              <div className="flex space-x-2">
                <Link to="/login">
                  <Button type="default">Login</Button>
                </Link>
                <Link to="/register">
                  <Button type="primary" className="bg-pink-600 border-pink-600">
                    Register
                  </Button>
                </Link>
              </div>
            )}
          </div>
        </div>
      </div>
    </header>
  );
};

export default Header; 