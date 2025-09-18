package com.progect.ordering.food_ordering.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.progect.ordering.food_ordering.dtos.CartItemStats;
import com.progect.ordering.food_ordering.dtos.CartRequest;
import com.progect.ordering.food_ordering.dtos.FoodnamePriceCount;
import com.progect.ordering.food_ordering.models.Food;
import com.progect.ordering.food_ordering.models.ProcessingRequest;
import com.progect.ordering.food_ordering.services.KafkaProducerService;
import com.progect.ordering.food_ordering.services.MarketplaceService;

import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RequestParam;




@Controller
@AllArgsConstructor
public class MarketplaceController {
    
    private MarketplaceService marketplaceService;
    private KafkaProducerService kafkaProducerService;
    
    @GetMapping("/marketplace")
    public String ServeAllAvailableFoods(Model model,Authentication authentication){
        List<Food> foods =  marketplaceService.getAllAvailableFood();
        model.addAttribute("foods",foods);
        if (authentication !=null){
            model.addAttribute("username",authentication.getName());
            model.addAttribute("numberOfItems", marketplaceService.getCartCount(authentication.getName()));        
        }else{
            model.addAttribute("username", "Hungry One");
        }
        return "marketplace";
    }
    
    @PostMapping("/addToCart")
    @ResponseBody
    public ResponseEntity<String> addToCart(@RequestBody CartRequest cartRequest, Authentication authentication) {
        try{
            marketplaceService.addCartItem(authentication.getName(),cartRequest.getFoodId());
            return ResponseEntity.ok("{\"message\":\"Fine\"}");
        }catch(Exception e){
            return new ResponseEntity<>("{\"message\":\"Ooops something went horibly wrong\"}",HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/decrementFromCart")
    @ResponseBody
    public ResponseEntity<String> decrementFromCart(@RequestBody CartRequest cartRequest, Authentication authentication) {
        try{
            marketplaceService.decrementCartItem(authentication.getName(),cartRequest.getFoodId());
            return ResponseEntity.ok("Fine");
        }catch(Exception e){
            return new ResponseEntity<>("Ooops something went horibly wrong",HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/cartInfo")
    @ResponseBody
    public ResponseEntity<List<CartItemStats>> getMethodName(Authentication authentication) {
        List<CartItemStats> cartItems;
        try{
            cartItems = marketplaceService.getAllCartItemsOfUser(authentication.getName());
            return new ResponseEntity<>(cartItems, HttpStatus.OK);
        }catch(Exception e){
            cartItems = new ArrayList<>();
            return new ResponseEntity<>(cartItems, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/deleteFromCart")
    @ResponseBody
    public ResponseEntity<String> deleteFromCart(@RequestBody CartRequest cartRequest, Authentication authentication) {
        try{
            marketplaceService.deleteCartItem(authentication.getName(),cartRequest.getFoodId());
            return ResponseEntity.ok("Fine");
        }catch(Exception e){
            return new ResponseEntity<>("Ooops something went horibly wrong",HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/paying")
    public String getPaying(Model model,Authentication authentication) {
        double totalCost = 0;
        List<CartItemStats> cartItems;
        List<FoodnamePriceCount> items;
        try{
            cartItems = marketplaceService.getAllCartItemsOfUser(authentication.getName());
            items = new ArrayList<>();
            for (CartItemStats c : cartItems){
                c.setCost(c.getCost()*c.getQuantity());
                totalCost +=(c.getCost()*c.getQuantity()); 
                items.add(new FoodnamePriceCount(c.getFoodName(), (double)(c.getCost()*c.getQuantity()), c.getQuantity()));
            }
            // Create a payment request and send a request to other microservice to prep the url;
            ProcessingRequest pr = marketplaceService.createProcessingRequest(items,totalCost,authentication.getName());
            kafkaProducerService.sendPaymentRequest( pr.getId(), totalCost);
            
            model.addAttribute("transactionId", pr.getId());
            model.addAttribute("cartItemsList", cartItems);
            model.addAttribute("totalCost", totalCost);
            return "paying";
        }catch(Exception e){
            e.printStackTrace();
            return "redirect:marketplace";
        }
    }
    
    @GetMapping("/api/payment-status")
    @ResponseBody
    public ResponseEntity<Map<String,Object>> getMethodName(@RequestParam Long transactionId) {
        // 1. Look up the ProcessingRequest by its ID
        ProcessingRequest pr = marketplaceService.getProcessingRequestById(transactionId);
        
        // 2. Handle the case where the transaction ID is not found
        if (pr == null) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("statusValue", 2); // Not found or pending
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }

        // 3. Prepare the response
        Map<String, Object> response = new HashMap<>();
        response.put("statusValue", pr.getStatus()); // Get the status from the database
        response.put("redirectUrl", pr.getPayment_url()); // Get the redirect URL
        
        // 4. Return the response with an OK status
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
}
