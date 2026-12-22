package com.stackminds.odc_connect.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Compétence du référentiel (ex. « Java », « SQL »), rattachée à une catégorie (ex. « Backend », « Data »).
 * Partagée entre les participants ({@link ParticipantSkillModel}) et les offres ({@link OfferSkillModel}).
 */
@Entity
@Table(name = "skills")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SkillModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "public_id", nullable = false, updatable = false, unique = true)
	private UUID publicId;

	@Column(nullable = false, unique = true, length = 100)
	private String name;

	@Column(length = 100)
	private String category;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	public SkillModel(String name, String category) {
		this.publicId = UUID.randomUUID();
		this.name = requireName(name);
		this.category = category;
	}

	/** Renomme la compétence (l'unicité du nom est vérifiée par le service). */
	public void rename(String name) {
		this.name = requireName(name);
	}

	/** Change la catégorie ; {@code null} retire la compétence de toute catégorie. */
	public void changeCategory(String category) {
		this.category = category;
	}

	private static String requireName(String name) {
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("Le nom de la compétence est obligatoire");
		}
		return name.strip();
	}

	@Override
	public boolean equals(Object o) {
		return o instanceof SkillModel other && getPublicId().equals(other.getPublicId());
	}

	@Override
	public int hashCode() {
		return getPublicId().hashCode();
	}
}
