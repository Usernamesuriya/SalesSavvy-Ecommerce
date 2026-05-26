package com.salessavvy.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.salessavvy.entities.CartItem;
import com.salessavvy.entities.Product;
import com.salessavvy.entities.ProductImage;
import com.salessavvy.entities.User;
import com.salessavvy.repositories.CartRepository;
import com.salessavvy.repositories.ProductImageRepository;
import com.salessavvy.repositories.ProductRepository;
import com.salessavvy.repositories.UserRepository;

@Service
public class CartService {
	
	@Autowired
	private CartRepository cartRepository;
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private ProductRepository productRepository;
	
	@Autowired
	private ProductImageRepository productImageRepository;
	
	// Get the total cart item count for a user
	public int getCartItemCount(int userId) {
		return cartRepository.countTotalItems(userId);
	}
	
	
	// add an items to the cart
	public void addToCart(int userld, int productId, int quantity) {
		User user = userRepository.findById(userld)
		.orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userld));
		
		Product product = productRepository.findById(productId)
		.orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
		
		// Fetch cart item for this userld and productid
		Optional<CartItem> existingItem = cartRepository.findByUserAndProduct (userld, productId);
		
		if (existingItem.isPresent()) {
			CartItem cartItem = existingItem.get();
			cartItem.setQuantity (cartItem.getQuantity() + quantity);
			cartRepository.save(cartItem);
		} else {
			CartItem newItem = new CartItem (user, product, quantity);
			cartRepository.save(newItem);
		}
	}
	
	// Get Cart Items for a User
	public Map<String, Object> getCartItems(int userId) {
		// Fetch the cart items for the user with product details
		List<CartItem> cartItems = cartRepository.findCartItemsWithProductDetails(userId);
	
		// Create a response map to hold the cart details
		Map<String, Object> response = new HashMap<>();
		User user = userRepository.findById(userId)
		    .orElseThrow(() -> new IllegalArgumentException("User not found"));
		
		response.put("username", user.getUsername());
		response.put("role", user.getRole().toString());
		
		// List to hold the product details
		List<Map<String, Object>> products = new ArrayList<>();
		int overallTotalPrice = 0;
		
		for (CartItem cartItem: cartItems) {
			Map<String, Object> productDetails = new HashMap<>();
			// Get product details
			Product product = cartItem.getProduct();
			
			// Fetch product images
			List<ProductImage> productImages = productImageRepository.findByProduct_ProductId(product.getProductId());
			String imageUrl = null;
			
			if(productImages != null && !productImages.isEmpty()) {
				imageUrl = productImages.get(0).getImageUrl();
				
			} else {
				// Set a default image if no images are available
				imageUrl = "default-image-url"; // you can replace this with your default image URl
			}
			
			// Populate product details
			productDetails.put("product_id", product.getProductId());
			productDetails.put("image_url", imageUrl);
			productDetails.put("name", product.getName());
			productDetails.put("description", product.getDescription());
			productDetails.put("price_per_unit", product.getPrice());
			productDetails.put("quantity", cartItem.getQuantity());
			productDetails.put("total_price", cartItem.getQuantity() * product.getPrice().doubleValue());
			
			// Add to products list
			products.add(productDetails);
			
			// Update overall total price
			overallTotalPrice += cartItem.getQuantity() * product.getPrice().doubleValue();
		}
		
			// Prepare the final cart response
			Map<String, Object> cart = new HashMap<>();
			cart.put("products", products);
			cart.put("overall_total_price", overallTotalPrice);
			response.put("cart", cart);
			
			return response;
	}
	
	// update cart item quantity
	public void updateCartItemQuantity(int userId, int productId, int quantity) {
		User user = userRepository.findById(userId)
			.orElseThrow(() -> new IllegalArgumentException("User not found"));
		
		Product product = productRepository.findById(productId)
			.orElseThrow(() -> new IllegalArgumentException("Product not found"));
		
		// Fetch cart item for this userld and productid
		Optional<CartItem> existingItem = cartRepository.findByUserAndProduct (userId, productId);
		if (existingItem.isPresent()) {
		CartItem cartItem = existingItem.get();
		
		if (quantity == 0) {
			deleteCartItem(userId, productId);
		} else {
		cartItem.setQuantity (quantity);
		cartRepository.save(cartItem);
		}
	   }
	}
	
	// delete cart item
	public void deleteCartItem(int userId, int productId) {
		User user = userRepository.findById(userId)
			.orElseThrow(() -> new IllegalArgumentException("User not found"));
		
		Product product = productRepository.findById(productId)
			.orElseThrow (() -> new IllegalArgumentException("Product not found"));
		cartRepository.deleteCartItem(userId, productId);
		}
}
	
	
