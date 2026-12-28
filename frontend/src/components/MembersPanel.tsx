import { useEffect, useState } from 'react';
import type { SyntheticEvent } from 'react';
import { getMembers, inviteMember, removeMember } from '../api/boards';
import type { Member, Role } from '../types';

export default function MembersPanel({ boardId, isOwner }: { boardId: number; isOwner: boolean }) {
  const [members, setMembers] = useState<Member[]>([]);
  const [email, setEmail] = useState('');
  const [role, setRole] = useState<Role>('MEMBER');
  const [message, setMessage] = useState('');

  useEffect(() => {
    getMembers(boardId).then(setMembers).catch((e: Error) => setMessage(e.message));
  }, [boardId]);

  async function invite(e: SyntheticEvent) {
    e.preventDefault();
    try {
      const member = await inviteMember(boardId, email.trim(), role);
      setMembers(old => [...old.filter(m => m.userId !== member.userId), member]);
      setEmail('');
      setMessage(`${member.name} is now a ${member.role.toLowerCase()}.`);
    } catch (err) {
      setMessage((err as Error).message);
    }
  }

  async function remove(member: Member) {
    if (!window.confirm(`Remove ${member.name} from this board?`)) return;
    try {
      await removeMember(boardId, member.userId);
      setMembers(old => old.filter(m => m.userId !== member.userId));
      setMessage('');
    } catch (err) {
      setMessage((err as Error).message);
    }
  }

  return (
    <details className="members">
      <summary>Members ({members.length})</summary>
      {members.map(m => (
        <div key={m.userId} className="member">
          <span>{m.name} ({m.email}): <b>{m.role}</b></span>
          {isOwner && m.role !== 'OWNER' && <button onClick={() => remove(m)}>Remove</button>}
        </div>
      ))}
      {isOwner && (
        <form className="invite" onSubmit={invite}>
          <input type="email" placeholder="Registered user's email" value={email}
            onChange={e => setEmail(e.target.value)} required />
          <select value={role} onChange={e => setRole(e.target.value as Role)}>
            <option value="MEMBER">Member</option>
            <option value="VIEWER">Viewer</option>
          </select>
          <button>Invite</button>
        </form>
      )}
      {message && <p>{message}</p>}
    </details>
  );
}