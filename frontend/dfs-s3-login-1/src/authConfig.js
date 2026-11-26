export const msalConfig = {
    auth: {
        clientId: "d55ac199-8411-413d-9e15-0538eeaaf5a9",

        authority:
            "https://login.microsoftonline.com/8c916b90-791b-4d64-ad7d-c67f56220dfb",

        redirectUri: "http://localhost:3000/"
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