package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "project")
@Getter
@Setter
@NoArgsConstructor
public class ProjectModel implements ProfileItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "participant_id", nullable = false)
	private ParticipantModel participant;

	@Column(name = "name", nullable = false, length = 150)
	private String name;

	@Column(length = 255)
	private String technologies;

	@Column(length = 2000)
	private String description;

	@Column(length = 500)
	private String url;
}
