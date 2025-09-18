package com.progect.ordering.food_ordering.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.progect.ordering.food_ordering.dtos.CartItemStats;
import com.progect.ordering.food_ordering.dtos.FoodnamePriceCount;
import com.progect.ordering.food_ordering.models.Cart;
import com.progect.ordering.food_ordering.models.Food;
import com.progect.ordering.food_ordering.models.ProcessingRequest;
import com.progect.ordering.food_ordering.models.User;
import com.progect.ordering.food_ordering.repos.CartRepository;
import com.progect.ordering.food_ordering.repos.FoodRepository;
import com.progect.ordering.food_ordering.repos.ProcessingRequestRepository;
import com.progect.ordering.food_ordering.repos.UserRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MarketplaceService {
    private final FoodRepository foodRepository; 
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProcessingRequestRepository processingRequestRepository;
    public List<Food> getAllAvailableFood(){
        return foodRepository.findByServed(true);
    }
    
    public int getCartCount(String name){
        try{
            User user = userRepository.findByUsername(name).get(); 
            List<Cart> carts = cartRepository.findByUserId(user.getId());
            int count = 0;
            for (Cart c:carts){
                count+=c.getQuantity();
            }
            return count;    
        }catch(Exception e){
            return 0;
        }
    }
    
    public void addCartItem(String username, Long foodId) throws Exception{
        Food food =foodRepository.findById(foodId).orElseThrow(() -> new Exception("Food not found: " + foodId));
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        Cart cartItem = cartRepository.findByUserAndFood(
            user,
            food
        ).orElse(null);
        if (cartItem ==null){
            Cart newCartItem = new Cart();
            newCartItem.setUser(user);
            newCartItem.setFood(food);
            newCartItem.setQuantity(1);
            newCartItem.setCreationDate(LocalDateTime.now());
            cartRepository.save(newCartItem);
        }else{
            cartItem.setQuantity(cartItem.getQuantity()+1);
            cartRepository.save(cartItem);
        }
    }
    
    public void decrementCartItem(String username, Long foodId) throws Exception{
        Food food =foodRepository.findById(foodId).orElseThrow(() -> new Exception("Food not found: " + foodId));
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        Cart cartItem = cartRepository.findByUserAndFood(
            user,
            food
        ).orElse(null);
        if (cartItem == null){
            return ;
        }else{
            if (cartItem.getQuantity()>1){
                cartItem.setQuantity(cartItem.getQuantity()-1);
                cartRepository.save(cartItem);
            }else{
                cartRepository.delete(cartItem);
            }
        }  
    }
    
    public void deleteCartItem(String username, Long foodId) throws Exception{
        Food food =foodRepository.findById(foodId).orElseThrow(() -> new Exception("Food not found: " + foodId));
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        Cart cartItem = cartRepository.findByUserAndFood(user,food).orElse(null);
        
        cartRepository.delete(cartItem);
    }

    public List<CartItemStats> getAllCartItemsOfUser(String username)throws Exception{
        List<CartItemStats> cartItemsInfos = new ArrayList<>();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        List<Cart> cartItems = cartRepository.findByUserId(user.getId());
        
        for (Cart c : cartItems){
            CartItemStats cartItemStat = new CartItemStats();
            cartItemStat.setFoodId(c.getFood().getId());
            cartItemStat.setCost(c.getFood().getCost());
            cartItemStat.setFoodName(c.getFood().getName());
            cartItemStat.setQuantity(c.getQuantity());
            cartItemsInfos.add(cartItemStat);
        }

        return cartItemsInfos;
    }
    public ProcessingRequest createProcessingRequest(List<FoodnamePriceCount> items, double totalCost, String username) throws Exception{
        User user = userRepository.findByUsername(username).get();
        ProcessingRequest pr = new ProcessingRequest();
        pr.setTotalPrice(totalCost);
        pr.setItems(items);
        pr.setUser(user);
        pr.setStatus(0);
        pr = processingRequestRepository.save(pr);
        return pr;
    }
    public ProcessingRequest getProcessingRequestById(Long id){
        Optional<ProcessingRequest> optPr = processingRequestRepository.findById(id);
        if (optPr.isPresent()){
            return optPr.get();
        }else{
            return null;
        }
    }
    public void saveProcessingRequest(ProcessingRequest pr){
        processingRequestRepository.save(pr);
    }
}
