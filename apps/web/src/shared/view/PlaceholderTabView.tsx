interface PlaceholderTabViewProps {
  title: string;
  description: string;
}

export function PlaceholderTabView({
  title,
  description,
}: PlaceholderTabViewProps) {
  return (
    <section className="flex flex-1 flex-col items-center justify-center px-8 text-center">
      <div className="rounded-2xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-6 py-8">
        <h1 className="text-xl font-black text-white">{title}</h1>
        <p className="mt-2 text-sm text-[#9ea5bd]">{description}</p>
      </div>
    </section>
  );
}
