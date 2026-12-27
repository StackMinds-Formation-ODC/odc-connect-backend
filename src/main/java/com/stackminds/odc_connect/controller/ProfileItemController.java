package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.ProfileItemService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Routes communes aux listes du profil du participant connecté. */
public abstract class ProfileItemController<Q, R> {

	private final ProfileItemService<?, Q, R> service;
	private final CurrentUser currentUser;

	protected ProfileItemController(ProfileItemService<?, Q, R> service, CurrentUser currentUser) {
		this.service = service;
		this.currentUser = currentUser;
	}

	@GetMapping
	public List<R> list() {
		return service.list(currentUser.id());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public R create(@Valid @RequestBody Q request) {
		return service.create(currentUser.id(), request);
	}

	@PutMapping("/{id}")
	public R update(@PathVariable Long id, @Valid @RequestBody Q request) {
		return service.update(currentUser.id(), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		service.delete(currentUser.id(), id);
	}
}
