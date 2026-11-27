export const msalConfig = {
    auth: {
        clientId: "d55ac199-8411-413d-9e15-0538eeaaf5a9",

        authority:
            "https://login.microsoftonline.com/8c916b90-791b-4d64-ad7d-c67f56220dfb",

        //redirectUri: "https://localhost:3000/"
        redirectUri: window.location.origin + "/" // Utilizamos este redirect uri, para que la app vuelva desde donde se inició (localhost o ip publica)
    },

    cache: {
        cacheLocation: "sessionStorage"
    }
};

export const loginRequest = {
    scopes: ["openid", "profile", "email"]
};

export const apiRequest = {
    scopes: [
        "api://d55ac199-8411-413d-9e15-0538eeaaf5a9/acceso_as_user"
    ]
};