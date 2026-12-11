export type AuthUser = {
  id: string;
  fullName: string;
  email: string;
  role: "ADMIN";
  avatarUrl?: string | null;
};
