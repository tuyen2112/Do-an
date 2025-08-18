import { useSelector, useDispatch } from 'react-redux';
import { addToCart, removeFromCart, updateQuantity, clearCart } from '../features/cart/cartSlice';

const useCart = () => {
  const dispatch = useDispatch();
  const { items, total, itemCount } = useSelector((state) => state.cart);

  const addItem = (item) => {
    dispatch(addToCart(item));
  };

  const removeItem = (itemId, itemType) => {
    dispatch(removeFromCart({ id: itemId, type: itemType }));
  };

  const updateItemQuantity = (itemId, itemType, quantity) => {
    dispatch(updateQuantity({ id: itemId, type: itemType, quantity }));
  };

  const clearAllItems = () => {
    dispatch(clearCart());
  };

  const getItemById = (itemId, itemType) => {
    return items.find(item => item.id === itemId && item.type === itemType);
  };

  const getItemsByType = (type) => {
    return items.filter(item => item.type === type);
  };

  const getProducts = () => getItemsByType('product');
  const getServices = () => getItemsByType('service');

  return {
    items,
    total,
    itemCount,
    addItem,
    removeItem,
    updateItemQuantity,
    clearAllItems,
    getItemById,
    getItemsByType,
    getProducts,
    getServices,
  };
};

export default useCart; 