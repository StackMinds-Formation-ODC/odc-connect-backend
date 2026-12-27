package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "formation")
@Getter
@Setter
@NoArgsConstructor
public class FormationModel implements ProfileItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "participant_id", nullable = false)
	private ParticipantModel participant;

	@Column(name = "degree", nullable = false, length = 150)
	private String degree;

	@Column(name = "school", nullable = false, length = 150)
	private String school;

	@Column(name = "start_year", nullable = false)
	private Integer start_year;

	@Column(name = "end_year")
	private Integer end_year;

	@Column(length = 2000)
	private String description;
}
