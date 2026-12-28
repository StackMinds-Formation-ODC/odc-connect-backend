package com.stackminds.odc_connect.model;

/** Élément d'un profil, appartenant à un seul participant. */
public interface ProfileItem {

	Long getId();

	ParticipantModel getParticipant();

	void setParticipant(ParticipantModel participant);
}
