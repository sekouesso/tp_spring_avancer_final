package com.banksphere.constant;

public interface MessageConstant {

    // ====================== MESSAGES DE SUCCÈS ======================
    String SUCCESS = "success.operation";
    String SUCCESS_LOGIN = "success.login";
    String SUCCESS_REGISTER = "success.register";
    String SUCCESS_LOGOUT = "success.logout";
    String SUCCESS_REFRESH = "success.refresh";
    String SUCCESS_PROFILE_UPDATED = "success.profile.updated";
    String SUCCESS_CREATED = "success.created";
    String SUCCESS_UPDATED = "success.updated";
    String SUCCESS_DELETED = "success.deleted";

    // ====================== Anciens constants que tu utilisais ======================
    String LOGIN_SUCCESS = "Connexion réussie";
    String REGISTER_SUCCESS = "Inscription réussie";
    String LOGOUT_SUCCESS = "Déconnexion réussie";
    String REFRESH_SUCCESS = "Token rafraîchi avec succès";
    String BADCREDENTIALS = "Identifiants incorrects";

    // ====================== ERREURS D'AUTHENTIFICATION ======================
    String ERROR_INVALID_CREDENTIALS = "error.invalid.credentials";
    String ERROR_UNAUTHORIZED = "error.unauthorized";
    String ERROR_FORBIDDEN = "error.forbidden";
    String ERROR_REFRESH_TOKEN_INVALID = "error.refresh.token.invalid";
    String ERROR_REFRESH_TOKEN_MISSING = "error.refresh.token.missing";

    // ====================== ERREURS OTP ======================
    String ERROR_INVALID_OTP = "error.otp.invalid";        // ← Ajouté comme tu l'as demandé
    String ERROR_OTP_REQUIRED = "error.otp.required";
    String ERROR_EXPIRED_OTP = "error.otp.expired";

    // ====================== ERREURS DE VALIDATION ======================
    String ERROR_VALIDATION = "error.validation";
    String ERROR_BAD_REQUEST = "error.bad.request";

    // ====================== ERREURS COURANTES ======================
    String ERROR_NOT_FOUND = "error.not.found";
    String ERROR_INTERNAL_SERVER = "error.internal.server";

    // ====================== ERREURS MÉTIER ======================
    String ERROR_INSUFFICIENT_BALANCE = "error.account.insufficient.balance";
    String ERROR_ACCOUNT_INACTIVE = "error.account.inactive";
    String ERROR_ACCOUNT_NOT_FOUND = "error.account.not.found";
    String ERROR_BENEFICIARY_NOT_FOUND = "error.beneficiary.not.found";
    String ERROR_BENEFICIARY_NOT_OWNED = "error.beneficiary.not.owned";
    String ERROR_TRANSACTION_NOT_FOUND = "error.transaction.not.found";
    String ERROR_USER_NOT_FOUND = "error.user.not.found";
    String ERROR_EMAIL_ALREADY_EXISTS = "error.email.already.exists";
    String ERROR_PHONE_ALREADY_EXISTS = "error.phone.already.exists";

    // ====================== ERREURS TECHNIQUES ======================
    String ERROR_INVALID_TOKEN = "error.token.invalid";
    String ERROR_EXPIRED_TOKEN = "error.token.expired";
    String ERROR_DOCUMENT_NOT_FOUND = "error.document.not.found";
    String ERROR_ACCESS_DENIED = "error.access.denied";
}