package com.stackminds.odc_connect.model;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Centres d'intérêt proposés ; la colonne du participant en garde les codes, séparés par des virgules. */
public enum InterestEnum {
	SPORT, CINEMA, MUSIC, READING, COOKING, TRAVEL,
	PHOTOGRAPHY, ART, DANCE, VIDEO_GAMES, TECHNOLOGY,
	ENTREPRENEURSHIP, HISTORY, FASHION, VOLUNTEERING;

	public static final int MAX_PER_PARTICIPANT = 3;

	/** Valeur à enregistrer, {@code null} si rien n'est choisi. */
	public static String join(List<InterestEnum> interests) {
		return interests.isEmpty() ? null : interests.stream().map(Enum::name).collect(Collectors.joining(","));
	}

	public static List<InterestEnum> parse(String stored) {
		return stored == null ? List.of() : Arrays.stream(stored.split(",")).map(InterestEnum::valueOf).toList();
	}
}
