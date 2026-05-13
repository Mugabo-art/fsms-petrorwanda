import { createFileRoute, useNavigate } from "@tanstack/react-router";
import { useState, useEffect } from "react";
import { Flame, ShieldCheck, ArrowRight, Loader2, User, Lock } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Card, CardContent, CardHeader, CardTitle, CardDescription, CardFooter } from "@/components/ui/card";
import { useAuth } from "@/lib/auth";
import api from "@/lib/api";
import { toast } from "sonner";

export const Route = createFileRoute("/login")({
  component: LoginPage,
});

function LoginPage() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const { login, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  // If already authenticated, redirect to dashboard immediately
  useEffect(() => {
    if (isAuthenticated) {
      navigate({ to: "/dashboard" });
    }
  }, [isAuthenticated, navigate]);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!username || !password) {
      toast.error("Please enter both username and password.");
      return;
    }

    setIsLoading(true);
    try {
      const response = await api.post("/auth/login", { username, password });
      login(response.data);
      toast.success(`Welcome back, ${response.data.username}!`);
      navigate({ to: "/dashboard" });
    } catch (error: any) {
      console.error("Login failed:", error);
      const message = error.response?.data || "Invalid username or password.";
      toast.error(message);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="relative flex min-h-screen items-center justify-center overflow-hidden bg-background">
      {/* Dynamic Background Mesh */}
      <div className="absolute inset-0 -z-10 bg-background">
        <div className="absolute inset-0 gradient-mesh opacity-40 animate-pulse-glow" />
      </div>

      <div className="container relative z-10 mx-auto px-4">
        <div className="mx-auto w-full max-w-[420px]">
          {/* Logo Section */}
          <div className="mb-8 flex flex-col items-center justify-center gap-3">
            <div className="flex h-16 w-16 items-center justify-center rounded-2xl gradient-primary shadow-glow animate-float">
              <Flame className="h-9 w-9 text-primary-foreground" />
            </div>
            <div className="text-center">
              <h1 className="text-3xl font-extrabold tracking-tighter text-gradient">PetroRwanda FSMS</h1>
              <p className="text-xs uppercase tracking-[0.2em] text-muted-foreground font-semibold">Enterprise Management Console</p>
            </div>
          </div>

          <Card className="glass-card overflow-hidden border-border/50 shadow-2xl">
            <CardHeader className="space-y-1 pb-6 pt-8 text-center">
              <CardTitle className="text-2xl font-bold tracking-tight">System Login</CardTitle>
              <CardDescription className="text-sm">
                Enter your credentials to access the station network.
              </CardDescription>
            </CardHeader>
            <form onSubmit={handleLogin}>
              <CardContent className="grid gap-5 px-8">
                <div className="grid gap-2">
                  <div className="relative">
                    <User className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                    <Input
                      id="username"
                      placeholder="Username"
                      type="text"
                      autoCapitalize="none"
                      autoComplete="username"
                      autoCorrect="off"
                      disabled={isLoading}
                      className="pl-10 h-12 bg-background/50 focus-visible:ring-primary"
                      value={username}
                      onChange={(e) => setUsername(e.target.value)}
                    />
                  </div>
                </div>
                <div className="grid gap-2">
                  <div className="relative">
                    <Lock className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                    <Input
                      id="password"
                      placeholder="Password"
                      type="password"
                      autoComplete="current-password"
                      disabled={isLoading}
                      className="pl-10 h-12 bg-background/50 focus-visible:ring-primary"
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                    />
                  </div>
                </div>
                <Button
                  className="h-12 w-full font-bold gradient-primary shadow-lg transition-all hover:opacity-90 active:scale-[0.98]"
                  type="submit"
                  disabled={isLoading}
                >
                  {isLoading ? (
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                  ) : (
                    <>
                      Sign In to Console
                      <ArrowRight className="ml-2 h-4 w-4" />
                    </>
                  )}
                </Button>
              </CardContent>
            </form>
            <CardFooter className="flex flex-col gap-4 border-t border-border/40 bg-muted/30 px-8 py-6">
              <div className="flex items-center gap-2 text-xs text-muted-foreground">
                <ShieldCheck className="h-3.5 w-3.5 text-success" />
                <span>Encrypted secure session active</span>
              </div>
            </CardFooter>
          </Card>

          <p className="mt-8 px-8 text-center text-xs leading-relaxed text-muted-foreground">
            PetroRwanda Group Internal Application. Unauthorized access is prohibited and monitored.
            <br />
            <span className="mt-2 inline-block font-medium text-primary/70">Kigali, Rwanda · v1.0.4</span>
          </p>
        </div>
      </div>
    </div>
  );
}
