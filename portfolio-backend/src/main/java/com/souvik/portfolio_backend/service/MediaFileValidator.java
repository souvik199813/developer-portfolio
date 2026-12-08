package com.souvik.portfolio_backend.service;

import com.souvik.portfolio_backend.exception.BadRequestException;
import com.souvik.portfolio_backend.model.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.*;
import javax.imageio.stream.MemoryCacheImageInputStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class MediaFileValidator {
	public static final int MAX_BYTES = 5 * 1024 * 1024;

	public record Validated(byte[] bytes, String fileName, String mime, MediaType type, Integer width, Integer height) {
	}

	public Validated validate(MultipartFile file, MediaPurpose purpose) {
		if (file == null || purpose == null || file.isEmpty() || file.getSize() > MAX_BYTES)
			throw new BadRequestException();
		String name = file.getOriginalFilename();
		if (name == null || name.isBlank() || name.length() > 200 || name.contains("/") || name.contains("\\")
				|| name.chars().anyMatch(Character::isISOControl))
			throw new BadRequestException();
		boolean pdf = purpose == MediaPurpose.RESUME_PDF || purpose == MediaPurpose.CERTIFICATE_PDF;
		try {
			byte[] bytes;
			try (var in = file.getInputStream()) {
				bytes = in.readNBytes(MAX_BYTES + 1);
			}
			if (bytes.length == 0 || bytes.length > MAX_BYTES)
				throw new BadRequestException();
			String lower = name.toLowerCase(Locale.ROOT);
			if (pdf) {
				if (!lower.endsWith(".pdf") || bytes.length < 5
						|| !new String(bytes, 0, 5, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"))
					throw new BadRequestException();
				try (var doc = Loader.loadPDF(bytes)) {
					if (doc.isEncrypted() || doc.getNumberOfPages() < 1 || doc.getNumberOfPages() > 50)
						throw new BadRequestException();
					checkPdf(doc.getDocumentCatalog().getCOSObject());
				}
				return new Validated(bytes, name, "application/pdf", MediaType.DOCUMENT, null, null);
			}
			try (var stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
				var readers = ImageIO.getImageReaders(stream);
				if (!readers.hasNext())
					throw new BadRequestException();
				var reader = readers.next();
				try {
					String fmt = reader.getFormatName().toLowerCase(Locale.ROOT);
					boolean png = fmt.equals("png"), jpg = fmt.equals("jpeg") || fmt.equals("jpg");
					if (!(png && lower.endsWith(".png") || jpg && (lower.endsWith(".jpg") || lower.endsWith(".jpeg"))))
						throw new BadRequestException();
					reader.setInput(stream, true, true);
					int w = reader.getWidth(0), h = reader.getHeight(0);
					if (w < 1 || h < 1 || w > 4096 || h > 4096 || (long) w * h > 8_000_000)
						throw new BadRequestException();
					BufferedImage image = reader.read(0);
					var clean = new BufferedImage(w, h, png ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
					var g = clean.createGraphics();
					try {
						g.drawImage(image, 0, 0, null);
					} finally {
						g.dispose();
						image.flush();
					}
					var out = new ByteArrayOutputStream();
					try {
						if (!ImageIO.write(clean, png ? "png" : "jpeg", out))
							throw new BadRequestException();
					} finally {
						clean.flush();
					}
					if (out.size() > MAX_BYTES)
						throw new BadRequestException();
					return new Validated(out.toByteArray(), name, png ? "image/png" : "image/jpeg", MediaType.IMAGE, w,
							h);
				} finally {
					reader.dispose();
				}
			}
		} catch (IOException | IllegalArgumentException e) {
			throw new BadRequestException();
		}
	}

	// Reject common active-content and embedded-file constructs; not a malware
	// scanner.
	private static void checkPdf(COSBase root) {
		Set<String> forbidden = Set.of("JavaScript", "JS", "AA", "OpenAction", "Launch", "EmbeddedFiles", "EF",
				"RichMedia", "XFA", "AcroForm", "SubmitForm", "ImportData", "GoToR", "GoToE", "Rendition", "Movie",
				"Sound", "FileAttachment");
		Set<COSBase> seen = Collections.newSetFromMap(new IdentityHashMap<>());
		Deque<COSBase> todo = new ArrayDeque<>();
		todo.add(root);
		while (!todo.isEmpty()) {
			COSBase x = todo.removeLast();
			if (!seen.add(x))
				continue;
			if (seen.size() > 100000)
				throw new BadRequestException();
			if (x instanceof COSObject obj) {
				if (obj.getObject() != null)
					todo.add(obj.getObject());
			} else if (x instanceof COSDictionary dict) {
				for (COSName k : dict.keySet()) {
					if (forbidden.contains(k.getName()))
						throw new BadRequestException();
					COSBase v = dict.getItem(k);
					if (v != null)
						todo.add(v);
				}
			} else if (x instanceof COSArray a) {
				for (int i = 0; i < a.size(); i++) {
					COSBase v = a.get(i);
					if (v != null)
						todo.add(v);
				}
			} else if (x instanceof COSName n && forbidden.contains(n.getName()))
				throw new BadRequestException();
		}
	}
}
