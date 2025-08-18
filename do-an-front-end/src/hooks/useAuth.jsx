import { useSelector, useDispatch } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { login, logout, register, clearError } from '../features/auth/authSlice';

const useAuth = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const { user, isAuthenticated, loading, error, token } = useSelector((state) => state.auth);

  const handleLogin = async (credentials) => {
    try {
      await dispatch(login(credentials)).unwrap();
      return { success: true };
    } catch (error) {
      return { success: false, error: error.message };
    }
  };

  const handleLogout = () => {
    dispatch(logout());
    navigate('/');
  };

  const handleRegister = async (userData) => {
    try {
      await dispatch(register(userData)).unwrap();
      return { success: true };
    } catch (error) {
      return { success: false, error: error.message };
    }
  };

  const clearAuthError = () => {
    dispatch(clearError());
  };

  const isAdmin = user?.role === 'admin';
  const isStaff = user?.role === 'staff';
  const isCustomer = user?.role === 'user';

  return {
    user,
    isAuthenticated,
    loading,
    error,
    token,
    isAdmin,
    isStaff,
    isCustomer,
    login: handleLogin,
    logout: handleLogout,
    register: handleRegister,
    clearError: clearAuthError,
  };
};

export default useAuth; 