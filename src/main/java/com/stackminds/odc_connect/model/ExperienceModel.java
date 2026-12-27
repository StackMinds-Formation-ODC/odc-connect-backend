package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "experience")
@Getter
@Setter
@NoArgsConstructor
public class ExperienceModel implements ProfileItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "participant_id", nullable = false)
	private ParticipantModel participant;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ExperienceTypeEnum type;

	@Column(name = "title", nullable = false, length = 150)
	private String title;

	@Column(name = "organization", length = 150)
	private String organization;

	@Column(name = "location", length = 150)
	private String location;

	@Column(name = "start_date", nullable = false)
	private LocalDate start_date;

	/** Null tant que l'expérience est en cours ou pour un évènement ponctuel. */
	@Column(name = "end_date")
	private LocalDate end_date;

	@Column(length = 2000)
	private String description;
}
