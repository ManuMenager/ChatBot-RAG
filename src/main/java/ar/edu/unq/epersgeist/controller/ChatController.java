package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.servicios.ia.ChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@CrossOrigin(origins = "*")

public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/preguntar")
    public String preguntar(@RequestParam String mensaje) {
        return chatService.preguntar(mensaje);
    }
}