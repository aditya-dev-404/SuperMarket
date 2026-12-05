/** "Showing reviews of <product> [Show all]" chip used by the vendor and admin pages. */
export default function ProductFilterChip({ product, onClear }) {
  if (!product) return null;

  return (
    <p className="inline-flex items-center gap-2 rounded-full bg-blue-50 px-3 py-1 text-sm text-blue-800">
      <span>
        Showing reviews of <strong>{product.name}</strong>
      </span>
      <button type="button" onClick={onClear} className="font-medium underline">
        Show all
      </button>
    </p>
  );
}
