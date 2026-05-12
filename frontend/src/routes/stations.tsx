import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { Topbar } from "@/components/topbar";
import { StatusBadge } from "@/components/status-badge";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { MapPin, Plus, Pencil, User } from "lucide-react";
import { toast } from "sonner";

export const Route = createFileRoute("/stations")({
  head: () => ({ meta: [{ title: "Station Management — PetroRwanda FSMS" }] }),
  component: Stations,
});

const stations = [
  { name: "Kigali Central", location: "Nyarugenge, Kigali", manager: "Aline Uwase", status: "active" },
  { name: "Nyarutarama", location: "Gasabo, Kigali", manager: "Eric Habimana", status: "active" },
  { name: "Musanze Hub", location: "Musanze, Northern", manager: "Diane Mukamana", status: "active" },
  { name: "Huye Junction", location: "Huye, Southern", manager: "Patrick Nshimiyimana", status: "inactive" },
  { name: "Rubavu Lakeside", location: "Rubavu, Western", manager: "Claudine Ingabire", status: "active" },
  { name: "Muhanga Road", location: "Muhanga, Southern", manager: "Jean-Paul Kagabo", status: "active" },
  { name: "Rwamagana East", location: "Rwamagana, Eastern", manager: "Solange Iribagiza", status: "inactive" },
  { name: "Kayonza Gateway", location: "Kayonza, Eastern", manager: "Bosco Niyonzima", status: "active" },
];

function Stations() {
  const [open, setOpen] = useState(false);
  return (
    <>
      <Topbar title="Station Management" subtitle="Manage stations, managers and operational status" />
      <main className="space-y-6 p-4 md:p-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <Input placeholder="Search stations…" className="w-full max-w-xs" />
          <Dialog open={open} onOpenChange={setOpen}>
            <DialogTrigger asChild>
              <Button className="gradient-accent text-accent-foreground hover:opacity-90">
                <Plus className="mr-2 h-4 w-4" /> Add Station
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Add a New Station</DialogTitle>
                <DialogDescription>Register a new fuel station in the network.</DialogDescription>
              </DialogHeader>
              <form className="grid gap-4 py-2" onSubmit={(e) => { e.preventDefault(); toast.success("Station added"); setOpen(false); }}>
                <div className="grid gap-2"><Label>Station Name</Label><Input placeholder="e.g. Kigali North" /></div>
                <div className="grid gap-2"><Label>Location</Label><Input placeholder="District, Province" /></div>
                <div className="grid gap-2"><Label>Manager</Label><Input placeholder="Full name" /></div>
                <DialogFooter>
                  <Button type="submit" className="gradient-accent text-accent-foreground">Create Station</Button>
                </DialogFooter>
              </form>
            </DialogContent>
          </Dialog>
        </div>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {stations.map((s) => (
            <Card key={s.name} className="glass-card group transition hover:-translate-y-0.5 hover:shadow-lg">
              <CardContent className="p-5">
                <div className="flex items-start justify-between">
                  <div className="flex h-10 w-10 items-center justify-center rounded-xl gradient-primary shadow-md">
                    <MapPin className="h-5 w-5 text-primary-foreground" />
                  </div>
                  <StatusBadge status={s.status === "active" ? "good" : "critical"}>
                    {s.status === "active" ? "Active" : "Inactive"}
                  </StatusBadge>
                </div>
                <h3 className="mt-4 text-base font-semibold">{s.name}</h3>
                <p className="mt-1 text-xs text-muted-foreground">{s.location}</p>
                <div className="mt-4 flex items-center gap-2 border-t border-border pt-3">
                  <User className="h-3.5 w-3.5 text-muted-foreground" />
                  <span className="text-xs text-muted-foreground">{s.manager}</span>
                  <Button variant="ghost" size="icon" className="ml-auto h-7 w-7 opacity-0 transition group-hover:opacity-100">
                    <Pencil className="h-3.5 w-3.5" />
                  </Button>
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      </main>
    </>
  );
}
