package com.rytways.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rytways.model.ClientUsers;
import com.rytways.repository.ClientUserRepository;
import com.rytways.service.ClientUserService;

@RestController
@RequestMapping("/clientUsers")
public class ClientUserController {

	private final ClientUserService userService;

	@Autowired
	private ClientUserRepository userRepo;
	
	@Autowired
	public ClientUserController(ClientUserService userService) {
		this.userService = userService;
	}

	@PostMapping("/create")
	public ResponseEntity<Map<String, Object>> createUser(@RequestBody ClientUsers user) {
//         System.out.println("authorize====>"+SecurityUtils.getCurrentUser().getAuthorities());
//		String isSaved = "";

//		user = userService.saveCustomer(user);

//		return new ResponseEntity<ClientUsers>(userService.saveCustomer(user), HttpStatus.OK);
		Map<String, Object> response = new HashMap<>();
	    try {
	        ClientUsers savedUser = userService.saveCustomer(user);
	        response.put("status", 200);
	        response.put("message", "User Created Successfully");
	        response.put("data", savedUser);
	        return ResponseEntity.ok(response);
	    } catch (IllegalArgumentException e) {
	        response.put("status",400);
	        response.put("message", e.getMessage());
	        return ResponseEntity.badRequest().body(response);
	    } catch (Exception e) {
	        response.put("status", 500);
	        response.put("message", e.getMessage());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	@PostMapping("/update")
	public ResponseEntity<Map<String, Object>> updateUser(@RequestBody ClientUsers user) {
//         System.out.println("authorize====>"+SecurityUtils.getCurrentUser().getAuthorities());
//		String isSaved = "";

//		user = userService.saveCustomer(user);

//		return new ResponseEntity<ClientUsers>(userService.updateUser(user), HttpStatus.OK);
		Map<String, Object> response = new HashMap<>();
	    try {
	        ClientUsers savedUser = userService.updateUser(user);
	        response.put("status", 200);
	        response.put("message", "User Updated Successfully");
	        response.put("data", savedUser);
	        return ResponseEntity.ok(response);
	    } catch (IllegalArgumentException e) {
	        response.put("status", 400);
	        response.put("message", e.getMessage());
	        return ResponseEntity.badRequest().body(response);
	    } catch (Exception e) {
	        response.put("status", 500);
	        response.put("message", e.getMessage());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}

	@GetMapping("/users")
	public ResponseEntity<List<ClientUsers>> listcusotmers() {

		// Page<Users> custPage = userService.findCustomers(pageNum);

		// List<Users> customers = custPage.getContent();

		List<ClientUsers> customers = userRepo.findAll();

		return new ResponseEntity<>(customers, HttpStatus.OK);
	}

//	 @GetMapping("/loadOptions")
//	    public ResponseEntity <List<LoadOptionsDto>> loadCustomersOptions(){
//		 
//		 	//Page<Users> custPage  = userService.findCustomers(pageNum);
//		 	 
//		 	// List<Users> customers = custPage.getContent();
//		 
//		 	List<LoadOptionsDto> customers=userRepo.findLoadOptions();
//	       
//	        return new ResponseEntity<>(customers,HttpStatus.OK);
//	    }

	@PostMapping("/getById")
	public ResponseEntity<ClientUsers> loadUsersById(@RequestBody ClientUsers user) {

		Optional<ClientUsers> Materials = userRepo.findById(user.getUserId());
		if (Materials.isPresent()) {
			return new ResponseEntity<>(Materials.get(), HttpStatus.OK);
		} else {
			return new ResponseEntity<>(user, HttpStatus.OK);
		}
	}

	@PostMapping("/findByCustomer")
	public ResponseEntity<List<ClientUsers>> loadUsersByCustomerId(@RequestBody ClientUsers user) {
		List<ClientUsers> users = userRepo.findByCustomerId(user.getCustomerId());

		if (users != null && !users.isEmpty()) {
			return new ResponseEntity<>(users, HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

}
