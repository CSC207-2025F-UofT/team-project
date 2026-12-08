CREATE TABLE IF NOT EXISTS public.spotify_auth_tokens (
    username TEXT PRIMARY KEY REFERENCES public.users(username) ON DELETE CASCADE,
    refresh_token TEXT NOT NULL,
    scopes TEXT,
    authorized_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS public.spotify_music_profiles (
    username TEXT PRIMARY KEY REFERENCES public.users(username) ON DELETE CASCADE,
    spotify_user_id TEXT NOT NULL,
    top_track TEXT,
    top_artist TEXT,
    top_track_artist TEXT,
    top_genre TEXT,
    fetched_at TIMESTAMPTZ NOT NULL
);
