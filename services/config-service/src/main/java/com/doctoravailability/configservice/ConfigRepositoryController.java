package com.doctoravailability.configservice;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/config")
public class ConfigRepositoryController {

	private final PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

	@GetMapping("/services")
	public Map<String, List<String>> listServices() throws IOException {
		Resource[] resources = resolver.getResources("classpath:/config-repo/*.yml");
		List<String> files = Stream.of(resources)
				.map(Resource::getFilename)
				.filter(name -> name != null)
				.sorted()
				.toList();
		return Map.of("files", files);
	}

	@GetMapping("/{fileName:.+}")
	public Map<String, String> getConfigFile(@PathVariable String fileName) throws IOException {
		if (!fileName.endsWith(".yml")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "config file must end with .yml");
		}
		Resource resource = resolver.getResource("classpath:/config-repo/" + fileName);
		if (!resource.exists()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "config file not found: " + fileName);
		}
		String content = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		return Map.of("file", fileName, "content", content);
	}
}
