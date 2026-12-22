package com.stackminds.odc_connect.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/**
 * Classe d'association Participant - Skill : niveau maîtrisé et années d'expérience.
 * Composant de {@link ParticipantModel} : créée et supprimée uniquement via
 * {@link ParticipantModel#addSkill} / {@link ParticipantModel#removeSkill}.
 * La limite de 1 à 15 compétences par participant est une règle métier vérifiée en service.
 */
@Entity
@Table(
		name = "participant_skills",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_participant_skills_participant_skill",
				columnNames = {"participant_id", "skill_id"}
		)
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ParticipantSkillModel {

	/** Niveau minimal (débutant). */
	public static final int MIN_LEVEL = 1;
	/** Niveau maximal (expert). */
	public static final int MAX_LEVEL = 5;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "public_id", nullable = false, updatable = false, unique = true)
	private UUID publicId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "participant_id", nullable = false, updatable = false)
	private ParticipantModel participant;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "skill_id", nullable = false, updatable = false)
	private SkillModel skill;

	@Column(nullable = false)
	private int level;

	@Column(name = "years_experience", nullable = false)
	private int yearsExperience;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	/** Réservé à {@link ParticipantModel#addSkill} qui maintient les deux côtés de la relation. */
	ParticipantSkillModel(ParticipantModel participant, SkillModel skill, int level, int yearsExperience) {
		if (participant == null || skill == null) {
			throw new IllegalArgumentException("Le participant et la compétence sont obligatoires");
		}
		this.publicId = UUID.randomUUID();
		this.participant = participant;
		this.skill = skill;
		this.level = requireLevel(level);
		this.yearsExperience = requireYears(yearsExperience);
	}

	/** Met à jour le niveau et l'expérience déclarés pour cette compétence. */
	public void changeProficiency(int level, int yearsExperience) {
		this.level = requireLevel(level);
		this.yearsExperience = requireYears(yearsExperience);
	}

	private static int requireLevel(int level) {
		if (level < MIN_LEVEL || level > MAX_LEVEL) {
			throw new IllegalArgumentException(
					"Le niveau doit être compris entre " + MIN_LEVEL + " et " + MAX_LEVEL);
		}
		return level;
	}

	private static int requireYears(int yearsExperience) {
		if (yearsExperience < 0) {
			throw new IllegalArgumentException("Les années d'expérience ne peuvent pas être négatives");
		}
		return yearsExperience;
	}

	@Override
	public boolean equals(Object o) {
		return o instanceof ParticipantSkillModel other && getPublicId().equals(other.getPublicId());
	}

	@Override
	public int hashCode() {
		return getPublicId().hashCode();
	}
}
