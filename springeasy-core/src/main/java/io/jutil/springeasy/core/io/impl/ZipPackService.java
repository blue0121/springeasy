package io.jutil.springeasy.core.io.impl;

import io.jutil.springeasy.core.io.PackException;
import io.jutil.springeasy.core.io.PackService;
import io.jutil.springeasy.core.io.StorageException;
import io.jutil.springeasy.core.util.AssertUtil;
import io.jutil.springeasy.core.util.FileUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * @author Jin Zheng
 * @since 2023-03-27
 */
@Slf4j
public class ZipPackService implements PackService {
	private final String rootPath;

	public ZipPackService(String rootPath) {
		this.rootPath = rootPath;
	}

	@Override
	public void pack(String packPath, String... srcPaths) throws PackException {
		AssertUtil.notEmpty(packPath, "Pack path");
		AssertUtil.notEmpty(srcPaths, "Source Paths");
		var buf = new byte[IoConst.BUFFER_SIZE];
		var target = this.buildPath(true, rootPath, packPath);

		try (var out = new ZipOutputStream(Files.newOutputStream(target))) {
			for (var srcPath : srcPaths) {
				var src = FileUtil.buildPath(false, rootPath, srcPath);
				if (!Files.exists(src)) {
					throw new PackException(srcPath + " is not exists");
				}
				if (Files.isDirectory(src)) {
					var zipDir = new ZipDirectory(out, src, buf);
					Files.walkFileTree(src, zipDir);
				} else {
					ZipFileUtil.zip(out, src, src, buf);
				}
			}
		} catch (IOException e) {
			throw new PackException(e);
		}
		log.info("Create zip file: {}", packPath);
	}

	private Path buildPath(boolean isCreateDir, String...paths) {
		try {
			return FileUtil.buildPath(isCreateDir, paths);
		} catch (IOException e) {
			throw new StorageException(e);
		}
	}

	@Override
	public void unpack(String packPath, String unpackPath) throws PackException {
		AssertUtil.notEmpty(packPath, "Pack path");
		AssertUtil.notEmpty(unpackPath, "Unpack path");

		Path target = this.buildPath(false, rootPath, packPath);
		Path unzipRoot = this.buildPath(true, rootPath, unpackPath);

		if (!Files.exists(target)) {
			throw new PackException(packPath + " is not exists");
		}

		// 规范化目标根目录，防止后续比较出问题
		Path normalizedUnzipRoot;
		try {
			normalizedUnzipRoot = unzipRoot.toAbsolutePath().normalize();
		} catch (Exception e) {
			throw new PackException("Invalid unpack path", e);
		}

		try (ZipFile zip = new ZipFile(target.toFile())) {
			Enumeration<? extends ZipEntry> entries = zip.entries();
			while (entries.hasMoreElements()) {
				ZipEntry entry = entries.nextElement();
				String name = entry.getName();

				// 计算最终路径并规范化
				Path dest = normalizedUnzipRoot.resolve(name).normalize();

				// 关键防护：目标必须仍在 unzip 根目录下
				if (!dest.startsWith(normalizedUnzipRoot)) {
					throw new PackException("Zip Slip detected, entry outside target dir: " + name);
				}

				if (entry.isDirectory()) {
					if (!Files.exists(dest)) {
						Files.createDirectories(dest);
					}
				} else {
					// 确保父目录存在
					Path parent = dest.getParent();
					if (parent != null && !Files.exists(parent)) {
						Files.createDirectories(parent);
					}
					try (InputStream in = zip.getInputStream(entry)) {
						Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
					}
				}
			}
		} catch (IOException e) {
			throw new PackException(e);
		}

		log.info("Extract zip file: {}", packPath);
	}

}
