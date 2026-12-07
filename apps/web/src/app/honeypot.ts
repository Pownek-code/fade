// Name of the hidden "honeypot" field, shared by the form (client) and the Server Action.
// It lives in its own file because a "use server" file may only export async functions.
// Humans never see the field, so they leave it empty; simple bots fill every field.
export const HONEYPOT_FIELD = "website";
