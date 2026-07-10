package chess.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RootController {

	@GetMapping({"/", "/watch"})
	public String spa() {
		return "forward:/index.html";
	}
}
