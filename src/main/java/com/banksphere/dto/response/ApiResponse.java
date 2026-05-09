package com.banksphere.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class ApiResponse<T> {

    private String status; // ex: "success", "error"
    private T data;        // Les données réelles (ex: un CompteBancaireDTO ou une List<CompteBancaireDTO>)
    private String message;    // Un message optionnel (ex: "Opération réussie")

    // Constructeur pour une réponse succès
    public ApiResponse(T data) {
        this.status = "success";
        this.data = data;
        this.message = "Opération réussie";
    }

    public ApiResponse(String success, T data, String message) {
        this.status = success;
        this.data = data;
        this.message = message;
    }

    // ====================== SUCCÈS ======================

    public static <T> ApiResponse<T> success(T data, String successMessage) {
        return new ApiResponse<>("success", data, successMessage);
    }

    // constructeurs pour les erreurs
    public static ApiResponse<Object> error(String message) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setStatus("error");
        response.setMessage(message);
        response.setData(null);
        return response;
    }



    public static ApiResponse<Map<String, String>> errors(Map<String, String> errors) {
        ApiResponse<Map<String, String>> response = new ApiResponse<>();
        response.setStatus("error");
        response.setData(errors);
        response.setMessage("");
        return response;
    }
}


