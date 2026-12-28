package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.config.FileProperties;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Fichiers sur disque. Les noms sont choisis par le serveur et le format lu dans le contenu. */
@Slf4j
@Service
public class FileStorageService {

	private static final Pattern STORED_NAME = Pattern.compile("(photo|cv|poster|logo)-[0-9a-f-]{36}\\.(pdf|jpg|png|webp)");
	private static final Map<String, String> CONTENT_TYPES = Map.of(
			"pdf", "application/pdf", "jpg", "image/jpeg", "png", "image/png", "webp", "image/webp");

	private final Path directory;

	public FileStorageService(FileProperties properties) {
		this.directory = Path.of(properties.directory()).toAbsolutePath();
	}

	public record StoredFile(byte[] content, String contentType, String extension) {
	}

	/** @return le nom sous lequel le fichier est enregistré */
	public String store(FileKind kind, byte[] content) {
		String extension = extensionOf(content);
		if (extension == null || !kind.extensions.contains(extension)) {
			throw new IllegalArgumentException(kind.refusal);
		}
		String name = kind.prefix + "-" + UUID.randomUUID() + "." + extension;
		try {
			Files.createDirectories(directory);
			Files.write(directory.resolve(name), content);
		} catch (IOException e) {
			throw new UncheckedIOException("Enregistrement du fichier impossible", e);
		}
		return name;
	}

	public StoredFile load(String name) {
		if (!isStored(name) || !Files.isRegularFile(directory.resolve(name))) {
			throw new ResourceNotFoundException("Fichier introuvable");
		}
		String extension = name.substring(name.lastIndexOf('.') + 1);
		try {
			return new StoredFile(Files.readAllBytes(directory.resolve(name)), CONTENT_TYPES.get(extension), extension);
		} catch (IOException e) {
			throw new UncheckedIOException("Lecture du fichier impossible", e);
		}
	}

	/** Supprime une fois la transaction validée, pour ne pas perdre un fichier encore référencé. */
	public void deleteAfterCommit(String name) {
		if (!isStored(name)) {
			return;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				try {
					Files.deleteIfExists(directory.resolve(name));
				} catch (IOException e) {
					log.warn("Fichier non supprimé : {}", name, e);
				}
			}
		});
	}

	/** Écarte les adresses des données de démo et toute tentative de sortie du dossier. */
	private static boolean isStored(String name) {
		return name != null && STORED_NAME.matcher(name).matches();
	}

	private static String extensionOf(byte[] content) {
		String head = new String(content, 0, Math.min(content.length, 12), StandardCharsets.ISO_8859_1);
		if (head.startsWith("%PDF-")) {
			return "pdf";
		}
		if (head.startsWith("\u00ff\u00d8\u00ff")) {
			return "jpg";
		}
		if (head.startsWith("\u0089PNG")) {
			return "png";
		}
		return head.startsWith("RIFF") && head.endsWith("WEBP") ? "webp" : null;
	}
}
