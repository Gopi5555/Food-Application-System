package com.fooddelivery.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

	private final UserRepository repo;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public User create(@RequestBody User user) {
		return repo.save(user);
	}

	@GetMapping
	public List<User> all() {
		return repo.findAll();
	}

	@GetMapping("/{id}")
	public User get(@PathVariable Long id) {
		return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}

	@PutMapping("/{id}")
	public User update(@PathVariable Long id, @RequestBody User in) {
		User u = get(id);
		u.setName(in.getName());
		u.setPhone(in.getPhone());
		u.setAddress(in.getAddress());
		return repo.save(u);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		repo.deleteById(id);
	}
}
