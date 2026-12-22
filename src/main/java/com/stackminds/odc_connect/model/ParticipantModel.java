package com.stackminds.odc_connect.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Participant (apprenant) ODC à la recherche d'opportunités.
 * Sous-classe de {@link UserModel} (héritage JOINED) : la table {@code participants} partage la clé {@code id} de {@code users}.
 * Les champs du compte (e-mail, téléphone, statut…) sont portés par {@link UserModel}.
 */
@Entity
@Table(name = "participants")
@PrimaryKeyJoinColumn(name = "id")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ParticipantModel extends UserModel {

	/** Nombre de critères pris en compte dans le score de complétion. */
	private static final int COMPLETION_CRITERIA = 5;

	@Column(name = "matricule_odc", nullable = false, unique = true, updatable = false, length = 50)
	private String matriculeOdc;

	@Column(name = "first_name", nullable = false, length = 100)
	private String firstName;

	@Column(name = "last_name", nullable = false, length = 100)
	private String lastName;

	@Column(length = 2000)
	private String bio;

	@Column(name = "cv_pdf_url", length = 500)
	private String cvPdfUrl;

	@Column(name = "completion_score", nullable = false)
	private int completionScore;

	@Getter(AccessLevel.NONE)
	@OneToMany(mappedBy = "participant", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ParticipantSkillModel> participantSkills = new ArrayList<>();

	public ParticipantModel(String matriculeOdc, String firstName, String lastName) {
		this.matriculeOdc = requireText(matriculeOdc, "Le matricule ODC est obligatoire");
		this.firstName = requireText(firstName, "Le prénom est obligatoire");
		this.lastName = requireText(lastName, "Le nom est obligatoire");
		calculateCompletionScore();
	}

	/** Compétences du participant, en lecture seule : passer par {@link #addSkill} / {@link #removeSkill}. */
	public List<ParticipantSkillModel> getParticipantSkills() {
		return Collections.unmodifiableList(participantSkills);
	}

	/** Met à jour l'identité et la présentation du participant. */
	public void updateProfile(String firstName, String lastName, String bio) {
		this.firstName = requireText(firstName, "Le prénom est obligatoire");
		this.lastName = requireText(lastName, "Le nom est obligatoire");
		this.bio = bio;
		calculateCompletionScore();
	}

	/** Associe le CV (URL du PDF stocké) ; {@code null} le retire. */
	public void changeCv(String cvPdfUrl) {
		this.cvPdfUrl = cvPdfUrl;
		calculateCompletionScore();
	}

	/**
	 * Ajoute une compétence au profil. Le doublon et la limite de 15 compétences sont vérifiés
	 * par le service avant l'appel (la base rejette aussi le doublon).
	 */
	public ParticipantSkillModel addSkill(SkillModel skill, int level, int yearsExperience) {
		ParticipantSkillModel participantSkill = new ParticipantSkillModel(this, skill, level, yearsExperience);
		participantSkills.add(participantSkill);
		calculateCompletionScore();
		return participantSkill;
	}

	/** Retire une compétence du profil (la ligne est supprimée grâce à {@code orphanRemoval}). */
	public void removeSkill(SkillModel skill) {
		participantSkills.removeIf(ps -> ps.getSkill().equals(skill));
		calculateCompletionScore();
	}

	/**
	 * Recalcule le score de complétion du profil (0-100) : 5 critères pondérés à parts égales
	 * (prénom, nom, bio, CV, au moins une compétence). Pondération à valider avec le cahier des charges.
	 */
	public int calculateCompletionScore() {
		int filled = 0;
		if (hasText(firstName)) filled++;
		if (hasText(lastName)) filled++;
		if (hasText(bio)) filled++;
		if (hasText(cvPdfUrl)) filled++;
		if (!participantSkills.isEmpty()) filled++;
		this.completionScore = filled * 100 / COMPLETION_CRITERIA;
		return completionScore;
	}

	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}

	private static String requireText(String value, String message) {
		if (!hasText(value)) {
			throw new IllegalArgumentException(message);
		}
		return value.strip();
	}
}
