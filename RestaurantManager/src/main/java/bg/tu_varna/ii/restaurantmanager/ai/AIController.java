package bg.tu_varna.ii.restaurantmanager.ai;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ai-menu")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @GetMapping
    public String showAIPage() {
        return "ai-menu";
    }

    @PostMapping("/ask")
    public String askAI(
            @RequestParam("question") String question,
            Model model) {

        if (question == null || question.isBlank()) {
            model.addAttribute("errorMessage", "Моля, въведете въпрос.");
            return "ai-menu";
        }

        model.addAttribute("question", question);

        try {
            String answer = aiService.generateResponse(question);
            model.addAttribute("answer", answer);

        } catch (Exception e) {
            model.addAttribute("errorMessage", "Възникна грешка при комуникацията с AI асистента. Моля, опитайте отново.");
        }

        return "ai-menu";
    }
}
