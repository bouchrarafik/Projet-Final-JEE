package ma.rafik.ebankingbackend.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import ma.rafik.ebankingbackend.dtos.ChatMessageDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/chatbot")
@AllArgsConstructor
@Tag(name = "Chatbot", description = "Banking assistant chatbot (RAG-based)")
@SecurityRequirement(name = "bearerAuth")
public class ChatbotController {

    private static final Map<String[], String> BANKING_KB = new HashMap<>();

    static {
        BANKING_KB.put(new String[]{"compte", "account", "ouvrir", "créer", "create"},
            "Pour ouvrir un compte bancaire, vous avez besoin d'une pièce d'identité valide, d'un justificatif de domicile, et d'un dépôt initial. Contactez votre agence ou utilisez notre portail en ligne.");
        BANKING_KB.put(new String[]{"virement", "transfer", "transférer", "envoyer"},
            "Pour effectuer un virement, allez dans 'Comptes > Opérations > Virement'. Saisissez le compte source, le compte destinataire et le montant. Le virement est instantané pour les comptes internes.");
        BANKING_KB.put(new String[]{"solde", "balance", "montant"},
            "Vous pouvez consulter votre solde en temps réel dans la section 'Mes Comptes'. Le solde est mis à jour après chaque opération.");
        BANKING_KB.put(new String[]{"débit", "retrait", "debit", "retirer"},
            "Pour débiter un compte, utilisez 'Comptes > Opérations > Débit'. Le montant ne peut pas dépasser le solde disponible (plus le découvert autorisé pour les comptes courants).");
        BANKING_KB.put(new String[]{"crédit", "dépôt", "credit", "déposer", "verser"},
            "Pour créditer un compte, utilisez 'Comptes > Opérations > Crédit'. Entrez le montant et la description de l'opération.");
        BANKING_KB.put(new String[]{"client", "customer", "ajouter", "nouveau"},
            "Pour ajouter un nouveau client, allez dans 'Clients > Nouveau Client'. Remplissez le nom et l'adresse email du client.");
        BANKING_KB.put(new String[]{"taux", "intérêt", "interest", "rate"},
            "Le taux d'intérêt pour les comptes épargne varie entre 3.5% et 6% selon le profil client. Pour les comptes courants, un découvert autorisé peut être négocié.");
        BANKING_KB.put(new String[]{"sécurité", "security", "mot de passe", "password", "jwt"},
            "Notre application utilise JWT (JSON Web Tokens) pour sécuriser les accès. Les tokens expirent après 24h. Gardez vos identifiants confidentiels.");
        BANKING_KB.put(new String[]{"historique", "history", "opérations", "operations"},
            "L'historique de vos opérations est disponible dans 'Comptes > Historique'. Vous pouvez filtrer par date, type d'opération et paginer les résultats.");
        BANKING_KB.put(new String[]{"aide", "help", "bonjour", "hello", "salut"},
            "Bonjour! Je suis votre assistant bancaire intelligent. Je peux vous aider avec: les virements, les dépôts/retraits, la gestion des comptes, les clients, et plus encore. Comment puis-je vous aider?");
    }

    @PostMapping("/message")
    @Operation(summary = "Send message to chatbot", description = "RAG-based banking assistant chatbot")
    public ResponseEntity<ChatMessageDTO> sendMessage(@RequestBody ChatMessageDTO messageDTO) {
        String userMessage = messageDTO.getMessage().toLowerCase();
        String response = findBestResponse(userMessage);
        ChatMessageDTO botResponse = new ChatMessageDTO(response, "bot", "response");
        return ResponseEntity.ok(botResponse);
    }

    private String findBestResponse(String message) {
        for (Map.Entry<String[], String> entry : BANKING_KB.entrySet()) {
            for (String keyword : entry.getKey()) {
                if (message.contains(keyword.toLowerCase())) {
                    return entry.getValue();
                }
            }
        }
        return "Je n'ai pas compris votre question. Voici ce que je peux vous aider: \n" +
               "• Ouverture et gestion de comptes\n" +
               "• Virements et opérations bancaires\n" +
               "• Consultation de solde et historique\n" +
               "• Gestion des clients\n" +
               "• Questions sur la sécurité\n\n" +
               "Posez votre question en utilisant des mots-clés liés à ces sujets.";
    }
}
