package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.ProfileItem;
import com.stackminds.odc_connect.repository.ProfileItemRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

/**
 * Éléments du profil du participant connecté : chacun n'atteint que les siens.
 *
 * @param <E> entité, @param <Q> saisie, @param <R> réponse
 */
@Transactional(readOnly = true)
public abstract class ProfileItemService<E extends ProfileItem, Q, R> {

	private final ProfileItemRepository<E> repository;
	private final ParticipantService participantService;
	private final ProfileCompletionService completion;

	protected ProfileItemService(ProfileItemRepository<E> repository, ParticipantService participantService,
			ProfileCompletionService completion) {
		this.repository = repository;
		this.participantService = participantService;
		this.completion = completion;
	}

	public List<R> list(Long participantId) {
		participantService.getActiveParticipant(participantId);
		return repository.findByParticipantId(participantId).stream().sorted(order()).map(this::toResponse).toList();
	}

	@Transactional
	public R create(Long participantId, Q request) {
		ParticipantModel participant = participantService.getActiveParticipant(participantId);
		E item = newItem();
		item.setParticipant(participant);
		apply(request, item);
		E saved = repository.save(item);
		afterCreate(saved);
		completion.refresh(participant);
		return toResponse(saved);
	}

	@Transactional
	public R update(Long participantId, Long id, Q request) {
		E item = own(participantId, id);
		apply(request, item);
		return toResponse(item);
	}

	@Transactional
	public void delete(Long participantId, Long id) {
		E item = own(participantId, id);
		beforeDelete(item);
		repository.delete(item);
		completion.refresh(item.getParticipant());
	}

	private E own(Long participantId, Long id) {
		participantService.getActiveParticipant(participantId);
		return repository.findByIdAndParticipantId(id, participantId)
				.orElseThrow(() -> new ResourceNotFoundException("Élément introuvable sur votre profil"));
	}

	protected abstract E newItem();

	protected abstract void apply(Q request, E item);

	protected abstract R toResponse(E item);

	/** Ordre d'affichage : celui de la saisie par défaut. */
	protected Comparator<E> order() {
		return Comparator.comparing(ProfileItem::getId);
	}

	protected void afterCreate(E item) {
	}

	protected void beforeDelete(E item) {
	}
}
